'use client';

import type { RoleView, SetupLink, StaffDetail } from '@commerce/api-client';
import { Alert, Button, ConfirmDialog, TextArea, TextInput } from '@commerce/ui';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useState, type ReactNode } from 'react';

import { ProblemAlert } from '@/components/ProblemAlert';
import { admin } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';

import { SetupLinkNotice } from './SetupLinkNotice';

type Action = 'deactivate' | 'reactivate' | 'revoke' | 'setup' | 'mfaReset' | 'roles' | 'edit';

/**
 * Actions on a staff account. Changes that reduce access apply at once; granting a role creates an approval request
 * that another person decides (FR-STA-003). Every sensitive action asks for a reason, which goes into the audit record.
 */
export function StaffActions({ staff, roles }: { staff: StaffDetail; roles: RoleView[] }) {
  const t = useTranslations('Staff');
  const router = useRouter();
  const describe = useProblemText();
  const [action, setAction] = useState<Action | null>(null);
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);
  const [result, setResult] = useState<ReactNode>(null);
  const [link, setLink] = useState<SetupLink | null>(null);
  const [reason, setReason] = useState('');
  const [grant, setGrant] = useState<string[]>([]);
  const [remove, setRemove] = useState<string[]>([]);
  const [name, setName] = useState(staff.fullName);
  const [email, setEmail] = useState(staff.email);

  const held = new Set(staff.roles.map((r) => r.roleId));

  function open(next: Action) {
    setAction(next);
    setProblem(null);
    setReason('');
    setGrant([]);
    setRemove([]);
    setName(staff.fullName);
    setEmail(staff.email);
  }

  async function run() {
    setBusy(true);
    setProblem(null);
    try {
      switch (action) {
        case 'deactivate':
          await admin.deactivateStaff(staff.id, staff.version, reason);
          setResult(t('done.deactivated'));
          break;
        case 'reactivate':
          await admin.reactivateStaff(staff.id, staff.version, reason);
          setResult(t('done.reactivated'));
          break;
        case 'revoke': {
          const { sessionsEnded } = await admin.revokeSessions(staff.id, reason);
          setResult(t('done.revoked', { count: sessionsEnded }));
          break;
        }
        case 'setup':
          setLink(await admin.issueSetupLink(staff.id, reason));
          setResult(null);
          break;
        case 'mfaReset': {
          const request = await admin.requestSecondFactorReset(staff.id, reason);
          setResult(
            <>
              {t('done.mfaResetRequested')}{' '}
              <Link href={`/approvals/${request.id}`} className="text-text-link underline">
                {t('openRequest')}
              </Link>
            </>,
          );
          break;
        }
        case 'roles': {
          const outcome = await admin.changeRoles(staff.id, grant, remove, reason);
          setResult(
            <>
              {outcome.removedRoles.length > 0 ? (
                <span className="block">
                  {t('done.removed', { roles: outcome.removedRoles.join(', ') })}
                </span>
              ) : null}
              {outcome.grantRequests.length > 0 ? (
                <span className="block">
                  {t('done.grantRequested', { count: outcome.grantRequests.length })}{' '}
                  <Link href="/approvals?queue=MINE" className="text-text-link underline">
                    {t('openRequests')}
                  </Link>
                </span>
              ) : null}
            </>,
          );
          break;
        }
        case 'edit':
          await admin.updateStaff(staff.id, staff.version, {
            ...(name.trim() !== staff.fullName ? { fullName: name.trim() } : {}),
            ...(email.trim().toLowerCase() !== staff.email ? { email: email.trim() } : {}),
          });
          setResult(t('done.saved'));
          break;
        default:
          return;
      }
      setAction(null);
      router.refresh();
    } catch (error) {
      const text = describe(error);
      if (text.status === 412) {
        setProblem({ ...text, message: t('changedMeanwhile') });
        router.refresh();
      } else {
        setProblem(text);
      }
    } finally {
      setBusy(false);
    }
  }

  const reasonField = (
    <TextArea
      label={t('reason')}
      hint={t('reasonHint')}
      value={reason}
      onChange={(e) => setReason(e.target.value)}
      required
      maxLength={500}
    />
  );
  const dialogs: Record<
    Action,
    { title: string; body: string; confirm: string; tone?: 'destructive'; fields: ReactNode }
  > = {
    deactivate: {
      title: t('deactivateTitle'),
      body: t('deactivateBody'),
      confirm: t('deactivate'),
      tone: 'destructive',
      fields: reasonField,
    },
    reactivate: {
      title: t('reactivateTitle'),
      body: t('reactivateBody'),
      confirm: t('reactivate'),
      fields: reasonField,
    },
    revoke: {
      title: t('revokeTitle'),
      body: t('revokeBody'),
      confirm: t('revoke'),
      tone: 'destructive',
      fields: reasonField,
    },
    setup: {
      title: t('setupTitle'),
      body: t('setupBody'),
      confirm: t('issueLink'),
      fields: reasonField,
    },
    mfaReset: {
      title: t('mfaResetTitle'),
      body: t('mfaResetBody'),
      confirm: t('requestReset'),
      fields: reasonField,
    },
    edit: {
      title: t('editTitle'),
      body: t('editBody'),
      confirm: t('save'),
      fields: (
        <>
          <TextInput
            label={t('fullName')}
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
            maxLength={200}
            size="sm"
            error={problem?.fields['fullName']}
          />
          <TextInput
            label={t('email')}
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            maxLength={254}
            size="sm"
            error={problem?.fields['email']}
          />
        </>
      ),
    },
    roles: {
      title: t('rolesTitle'),
      body: t('rolesBody'),
      confirm: t('submitRoles'),
      fields: (
        <>
          <fieldset className="flex flex-col gap-2">
            <legend className="text-label">{t('rolesLegend')}</legend>
            {roles.map((role) => {
              const has = held.has(role.id);
              const checked = has ? !remove.includes(role.id) : grant.includes(role.id);
              return (
                <label key={role.id} className="flex items-start gap-2 text-body">
                  <input
                    type="checkbox"
                    className="mt-1 size-5"
                    checked={checked}
                    onChange={(e) => {
                      if (has) {
                        setRemove((list) =>
                          e.target.checked ? list.filter((x) => x !== role.id) : [...list, role.id],
                        );
                      } else {
                        setGrant((list) =>
                          e.target.checked ? [...list, role.id] : list.filter((x) => x !== role.id),
                        );
                      }
                    }}
                  />
                  <span>
                    {role.name}
                    <span className="block text-small text-text-muted">
                      {has
                        ? checked
                          ? t('roleKept')
                          : t('roleRemoved')
                        : checked
                          ? t('roleRequested')
                          : t('roleNotHeld')}
                    </span>
                  </span>
                </label>
              );
            })}
          </fieldset>
          {reasonField}
        </>
      ),
    },
  };
  const current = action ? dialogs[action] : null;

  if (staff.self) {
    return (
      <section aria-labelledby="actions" className="flex flex-col gap-3">
        <h2 id="actions" className="text-heading-section">
          {t('actions')}
        </h2>
        <p className="text-body text-text-secondary">
          {t('selfNote')}{' '}
          <Link href="/account" className="text-text-link underline">
            {t('ownAccount')}
          </Link>
        </p>
      </section>
    );
  }

  return (
    <section aria-labelledby="actions" className="flex flex-col gap-3">
      <h2 id="actions" className="text-heading-section">
        {t('actions')}
      </h2>
      {result ? <Alert tone="success">{result}</Alert> : null}
      {link ? <SetupLinkNotice link={link} /> : null}
      {!action ? <ProblemAlert problem={problem} /> : null}
      <div className="flex flex-wrap gap-2">
        <Button variant="secondary" size="sm" onClick={() => open('edit')}>
          {t('edit')}
        </Button>
        <Button variant="secondary" size="sm" onClick={() => open('roles')}>
          {t('changeRoles')}
        </Button>
        {staff.status === 'ACTIVE' ? (
          <Button variant="secondary" size="sm" onClick={() => open('deactivate')}>
            {t('deactivate')}
          </Button>
        ) : (
          <Button variant="secondary" size="sm" onClick={() => open('reactivate')}>
            {t('reactivate')}
          </Button>
        )}
        <Button
          variant="secondary"
          size="sm"
          onClick={() => open('revoke')}
          disabled={staff.activeSessions === 0}
          disabledReason={staff.activeSessions === 0 ? t('noSessions') : undefined}
        >
          {t('revoke')}
        </Button>
        <Button variant="secondary" size="sm" onClick={() => open('setup')}>
          {t('issueLink')}
        </Button>
        {staff.secondFactorEnrolled ? (
          <Button variant="secondary" size="sm" onClick={() => open('mfaReset')}>
            {t('requestReset')}
          </Button>
        ) : null}
      </div>
      <ConfirmDialog
        open={Boolean(current)}
        title={current?.title ?? ''}
        description={current?.body}
        confirmLabel={current?.confirm ?? ''}
        cancelLabel={t('cancel')}
        loading={busy}
        loadingLabel={t('working')}
        tone={current?.tone === 'destructive' ? 'destructive' : 'primary'}
        error={problem?.message}
        onConfirm={run}
        onCancel={() => setAction(null)}
      >
        {current?.fields}
      </ConfirmDialog>
    </section>
  );
}
