import type { ApprovalView, AuditRecord } from '@commerce/api-client';
import type { Metadata } from 'next';
import Link from 'next/link';
import { notFound } from 'next/navigation';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { ApprovalActions } from '@/components/approvals/ApprovalActions';
import { ApprovalStateBadge } from '@/components/approvals/ApprovalStateBadge';
import { formatDateTime, humanize } from '@/lib/format';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Approvals'))('detailTitle') };
}

/**
 * One approval request: what is proposed, who requested, decided, and carried it out (three different people where
 * the policy says so), and the actions open to the viewer. The server checks every action again.
 */
export default async function ApprovalDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const t = await getTranslations('Approvals');
  const { me } = await requireStaff();
  const { id } = await params;
  if (!/^[0-9a-f-]{36}$/i.test(id)) {
    notFound();
  }
  const result = await load<ApprovalView>(`/admin/approvals/${id}`);
  if (!result.ok) {
    return result.status === 404 ? notFound() : <AccessDenied />;
  }
  const request = result.data;
  const history = me.permissions.includes('AUDIT_VIEW')
    ? await load<{ items: AuditRecord[] }>('/admin/audit-records', {
        resourceType: 'APPROVAL_REQUEST',
        resourceId: id,
        size: 50,
      })
    : null;
  const operation = t.has(`operation.${request.operationType}` as 'operation.ACCESS_GRANT')
    ? t(`operation.${request.operationType}` as 'operation.ACCESS_GRANT')
    : humanize(request.operationType);

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-col gap-2">
        <Link href="/approvals" className="text-small text-text-link underline">
          {t('back')}
        </Link>
        <h1 className="flex flex-wrap items-center gap-3 text-heading-page">
          {operation} <ApprovalStateBadge state={request.state} />
        </h1>
      </div>

      <section aria-labelledby="proposal" className="flex flex-col gap-3">
        <h2 id="proposal" className="text-heading-section">
          {t('proposal')}
        </h2>
        <dl className="grid grid-cols-1 gap-x-6 gap-y-2 sm:grid-cols-[max-content_1fr]">
          {Object.entries(request.proposal).map(([key, value]) => (
            <div key={key} className="contents">
              <dt className="text-label text-text-secondary">
                {humanize(key.replace(/([a-z])([A-Z])/g, '$1_$2'))}
              </dt>
              <dd className="font-mono text-small break-all">
                {typeof value === 'string' ? value : JSON.stringify(value)}
              </dd>
            </div>
          ))}
          <dt className="text-label text-text-secondary">{t('reasonLabel')}</dt>
          <dd>{request.reason}</dd>
        </dl>
        {request.subjectType === 'STAFF' ? (
          <Link
            href={`/staff/${request.subjectId}`}
            className="self-start text-small text-text-link underline"
          >
            {t('openSubject')}
          </Link>
        ) : null}
      </section>

      <section aria-labelledby="steps" className="flex flex-col gap-3">
        <h2 id="steps" className="text-heading-section">
          {t('steps')}
        </h2>
        <ol className="flex flex-col gap-3">
          <Step
            label={t('step.requested')}
            person={request.requestedBy.name}
            at={request.requestedAt}
          />
          <Step
            label={request.state === 'REJECTED' ? t('step.rejected') : t('step.decided')}
            person={request.decidedBy?.name}
            at={request.decidedAt}
            note={request.decisionReason}
            pending={t('step.pendingDecision')}
          />
          <Step
            label={t('step.executed')}
            person={request.executedBy?.name}
            at={request.executedAt}
            pending={t('step.pendingExecution')}
          />
        </ol>
        {request.distinctExecutorRequired ? (
          <p className="text-small text-text-muted">{t('distinctExecutor')}</p>
        ) : null}
      </section>

      <ApprovalActions request={request} />

      {history?.ok && history.data.items.length > 0 ? (
        <section aria-labelledby="history" className="flex flex-col gap-3">
          <h2 id="history" className="text-heading-section">
            {t('history')}
          </h2>
          <ul className="flex flex-col gap-1 text-small">
            {history.data.items.map((record) => (
              <li key={record.id}>
                {formatDateTime(record.occurredAt)} · {humanize(record.action)} ·{' '}
                {record.actorName ?? humanize(record.actorType)} · {humanize(record.outcome)}
              </li>
            ))}
          </ul>
        </section>
      ) : null}
    </div>
  );
}

function Step({
  label,
  person,
  at,
  note,
  pending,
}: {
  label: string;
  person: string | null | undefined;
  at: string | null;
  note?: string | null;
  pending?: string;
}) {
  return (
    <li className="flex flex-col rounded-md border border-border-default p-3">
      <span className="text-label">{label}</span>
      {at ? (
        <span className="text-small text-text-secondary">
          {person ?? '—'} · {formatDateTime(at)}
        </span>
      ) : (
        <span className="text-small text-text-muted">{pending}</span>
      )}
      {note ? <span className="text-small">{note}</span> : null}
    </li>
  );
}
