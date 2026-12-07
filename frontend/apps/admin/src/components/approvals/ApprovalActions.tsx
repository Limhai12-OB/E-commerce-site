'use client';

import type { ApprovalView } from '@commerce/api-client';
import { Alert, Button, ConfirmDialog, TextArea } from '@commerce/ui';
import { useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useState } from 'react';

import { ProblemAlert } from '@/components/ProblemAlert';
import { admin } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';

type Kind = 'approve' | 'reject' | 'execute' | 'withdraw';

/**
 * The actions the server says the viewer may take now (`allowedActions`). Approving does not change anything yet;
 * carrying out is a separate step by another person. A request changed by someone else meanwhile (412 or 409) is
 * reloaded with an explanation instead of being overwritten.
 */
export function ApprovalActions({ request }: { request: ApprovalView }) {
  const t = useTranslations('Approvals');
  const router = useRouter();
  const describe = useProblemText();
  const [kind, setKind] = useState<Kind | null>(null);
  const [reason, setReason] = useState('');
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);
  const [done, setDone] = useState<string | null>(null);
  const allowed = request.allowedActions;
  const any = allowed.approve || allowed.reject || allowed.execute || allowed.withdraw;

  async function run() {
    setBusy(true);
    setProblem(null);
    try {
      if (kind === 'approve') {
        await admin.decide(request.id, request.version, 'APPROVE', reason.trim() || undefined);
        setDone(t('done.approved'));
      } else if (kind === 'reject') {
        await admin.decide(request.id, request.version, 'REJECT', reason.trim());
        setDone(t('done.rejected'));
      } else if (kind === 'execute') {
        await admin.execute(request.id, request.version);
        setDone(t('done.executed'));
      } else if (kind === 'withdraw') {
        await admin.withdraw(request.id, request.version);
        setDone(t('done.withdrawn'));
      }
      setKind(null);
      router.refresh();
    } catch (error) {
      const text = describe(error);
      if (text.status === 412 || text.code === 'INVALID_STATE') {
        setKind(null);
        setProblem({ ...text, message: t('changedMeanwhile') });
        router.refresh();
      } else {
        setProblem(text);
      }
    } finally {
      setBusy(false);
    }
  }

  return (
    <section aria-labelledby="actions" className="flex flex-col gap-3">
      <h2 id="actions" className="text-heading-section">
        {t('actions')}
      </h2>
      {done ? <Alert tone="success">{done}</Alert> : null}
      {!kind ? <ProblemAlert problem={problem} /> : null}
      {any ? (
        <div className="flex flex-wrap gap-2">
          {allowed.approve ? (
            <Button
              onClick={() => {
                setReason('');
                setKind('approve');
              }}
            >
              {t('approve')}
            </Button>
          ) : null}
          {allowed.reject ? (
            <Button
              variant="secondary"
              onClick={() => {
                setReason('');
                setKind('reject');
              }}
            >
              {t('reject')}
            </Button>
          ) : null}
          {allowed.execute ? (
            <Button onClick={() => setKind('execute')}>{t('execute')}</Button>
          ) : null}
          {allowed.withdraw ? (
            <Button variant="secondary" onClick={() => setKind('withdraw')}>
              {t('withdraw')}
            </Button>
          ) : null}
        </div>
      ) : (
        <p className="text-body text-text-secondary" data-testid="no-actions">
          {t(`noActions.${request.state}`)}
        </p>
      )}
      <ConfirmDialog
        open={kind !== null}
        title={kind ? t(`confirm.${kind}.title`) : ''}
        description={kind ? t(`confirm.${kind}.body`) : undefined}
        confirmLabel={kind ? t(kind) : ''}
        cancelLabel={t('cancel')}
        tone={kind === 'reject' || kind === 'withdraw' ? 'destructive' : 'primary'}
        loading={busy}
        loadingLabel={t('working')}
        error={problem?.message}
        onConfirm={run}
        onCancel={() => setKind(null)}
      >
        {kind === 'approve' || kind === 'reject' ? (
          <TextArea
            label={kind === 'reject' ? t('rejectReason') : t('approveNote')}
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            required={kind === 'reject'}
            maxLength={500}
          />
        ) : null}
      </ConfirmDialog>
    </section>
  );
}
