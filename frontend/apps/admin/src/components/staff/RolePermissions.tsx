'use client';

import type { PermissionView, RoleView } from '@commerce/api-client';
import { Alert, Badge, Button, ConfirmDialog, TextArea } from '@commerce/ui';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useMemo, useState, type ReactNode } from 'react';

import { admin } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';

/**
 * The permissions of a role, grouped by area (FR-STA-006). Removing a permission applies at once; adding one creates
 * an approval request. Permissions whose business decision is still open cannot be added (POLICY_NOT_CONFIGURED).
 */
export function RolePermissions({
  role,
  catalogue,
  editable,
  reasonNotEditable,
}: {
  role: RoleView;
  catalogue: PermissionView[];
  editable: boolean;
  reasonNotEditable: string;
}) {
  const t = useTranslations('Roles');
  const router = useRouter();
  const describe = useProblemText();
  const [selected, setSelected] = useState<Set<string>>(() => new Set(role.permissions));
  const [confirming, setConfirming] = useState(false);
  const [reason, setReason] = useState('');
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);
  const [result, setResult] = useState<ReactNode>(null);

  const groups = useMemo(() => {
    const map = new Map<string, PermissionView[]>();
    for (const permission of catalogue) {
      map.set(permission.group, [...(map.get(permission.group) ?? []), permission]);
    }
    return [...map.entries()];
  }, [catalogue]);

  const added = [...selected].filter((p) => !role.permissions.includes(p));
  const removed = role.permissions.filter((p) => !selected.has(p));
  const changed = added.length > 0 || removed.length > 0;

  async function save() {
    setBusy(true);
    setProblem(null);
    try {
      const outcome = await admin.setRolePermissions(role.id, role.version, [...selected], reason);
      setConfirming(false);
      setResult(
        <>
          {outcome.removed.length > 0 ? (
            <span className="block">{t('removedNow', { list: outcome.removed.join(', ') })}</span>
          ) : null}
          {outcome.grantRequest ? (
            <span className="block">
              {t('grantRequested')}{' '}
              <Link
                href={`/approvals/${outcome.grantRequest.id}`}
                className="text-text-link underline"
              >
                {t('openRequest')}
              </Link>
            </span>
          ) : null}
        </>,
      );
      router.refresh();
    } catch (error) {
      const text = describe(error);
      setProblem(text.status === 412 ? { ...text, message: t('changedMeanwhile') } : text);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="flex flex-col gap-4">
      {result ? <Alert tone="success">{result}</Alert> : null}
      {!editable ? (
        <Alert tone="info" live="none">
          {reasonNotEditable}
        </Alert>
      ) : null}
      {groups.map(([group, permissions]) => (
        <fieldset
          key={group}
          className="flex flex-col gap-2 rounded-lg border border-border-default p-4"
          disabled={!editable || busy}
        >
          <legend className="px-1 text-label">{group}</legend>
          {permissions.map((permission) => {
            const checked = selected.has(permission.code);
            const blocked = !permission.assignable && !role.permissions.includes(permission.code);
            return (
              <div key={permission.code} className="flex items-start gap-2">
                <input
                  id={`permission-${permission.code}`}
                  type="checkbox"
                  className="mt-1 size-5"
                  checked={checked}
                  disabled={blocked}
                  aria-describedby={`${permission.code}-desc`}
                  onChange={(e) => {
                    setResult(null);
                    setSelected((current) => {
                      const next = new Set(current);
                      if (e.target.checked) {
                        next.add(permission.code);
                      } else {
                        next.delete(permission.code);
                      }
                      return next;
                    });
                  }}
                />
                <span className="flex flex-col">
                  <label
                    htmlFor={`permission-${permission.code}`}
                    className="flex flex-wrap items-center gap-2 text-body"
                  >
                    <code>{permission.code}</code>
                    {permission.sensitive ? <Badge tone="warning">{t('sensitive')}</Badge> : null}
                    {blocked ? <Badge>{t('awaitingDecision')}</Badge> : null}
                  </label>
                  <span id={`${permission.code}-desc`} className="text-small text-text-secondary">
                    {permission.description}
                    {blocked && permission.pendingDecision
                      ? ` ${t('pendingDecision', { decision: permission.pendingDecision })}`
                      : ''}
                  </span>
                </span>
              </div>
            );
          })}
        </fieldset>
      ))}
      {editable ? (
        <Button
          className="self-start"
          disabled={!changed}
          onClick={() => {
            setProblem(null);
            setReason('');
            setConfirming(true);
          }}
        >
          {t('review')}
        </Button>
      ) : null}
      <ConfirmDialog
        open={confirming}
        title={t('confirmTitle')}
        description={
          <>
            {removed.length > 0 ? (
              <span className="block">{t('willRemove', { list: removed.join(', ') })}</span>
            ) : null}
            {added.length > 0 ? (
              <span className="block">{t('willRequest', { list: added.join(', ') })}</span>
            ) : null}
          </>
        }
        confirmLabel={t('submit')}
        cancelLabel={t('cancel')}
        loading={busy}
        loadingLabel={t('saving')}
        error={problem?.message}
        onConfirm={save}
        onCancel={() => setConfirming(false)}
      >
        <TextArea
          label={t('reason')}
          value={reason}
          onChange={(e) => setReason(e.target.value)}
          required
          maxLength={500}
        />
      </ConfirmDialog>
    </div>
  );
}
