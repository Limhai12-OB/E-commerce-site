import type { AuditRecord } from '@commerce/api-client';
import type { Metadata } from 'next';
import Link from 'next/link';
import { notFound } from 'next/navigation';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { formatDateTime, humanize } from '@/lib/format';
import { hasAny } from '@/lib/navigation';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Audit'))('detailTitle') };
}

/** One audit record with its previous and new values (sensitive values were redacted when the record was written). */
export default async function AuditRecordPage({ params }: { params: Promise<{ id: string }> }) {
  const t = await getTranslations('Audit');
  const { me } = await requireStaff();
  if (!hasAny(me.permissions, 'AUDIT_VIEW')) {
    return <AccessDenied />;
  }
  const { id } = await params;
  if (!/^[0-9a-f-]{36}$/i.test(id)) {
    notFound();
  }
  const result = await load<AuditRecord>(`/admin/audit-records/${id}`);
  if (!result.ok) {
    return result.status === 404 ? notFound() : <AccessDenied />;
  }
  const r = result.data;
  const rows: [string, React.ReactNode][] = [
    [t('when'), formatDateTime(r.occurredAt)],
    [t('who'), r.actorName ?? t(`actorTypes.${r.actorType}`)],
    [t('action'), humanize(r.action)],
    [t('outcome'), t(`outcomes.${r.outcome}`)],
    [t('record'), `${humanize(r.resourceType)}${r.resourceId ? ` · ${r.resourceId}` : ''}`],
    [t('reason'), r.reason ?? '—'],
    [t('sequence'), String(r.sequenceNumber)],
    [t('correlation'), r.correlationId ?? '—'],
  ];
  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <Link href="/audit" className="text-small text-text-link underline">
          {t('back')}
        </Link>
        <h1 className="text-heading-page">{t('detailTitle')}</h1>
      </div>
      <dl className="grid grid-cols-1 gap-x-6 gap-y-2 sm:grid-cols-[max-content_1fr]">
        {rows.map(([label, value]) => (
          <div key={label} className="contents">
            <dt className="text-label text-text-secondary">{label}</dt>
            <dd className="break-all">{value}</dd>
          </div>
        ))}
        {r.approvalRequestId ? (
          <>
            <dt className="text-label text-text-secondary">{t('approval')}</dt>
            <dd>
              <Link href={`/approvals/${r.approvalRequestId}`} className="text-text-link underline">
                {t('openApproval')}
              </Link>
            </dd>
          </>
        ) : null}
      </dl>
      <div className="grid gap-4 lg:grid-cols-2">
        <Values title={t('previous')} value={r.previousValues} empty={t('none')} />
        <Values title={t('next')} value={r.newValues} empty={t('none')} />
      </div>
    </div>
  );
}

function Values({
  title,
  value,
  empty,
}: {
  title: string;
  value: Record<string, unknown> | null;
  empty: string;
}) {
  return (
    <section className="flex flex-col gap-2">
      <h2 className="text-heading-subsection">{title}</h2>
      {value ? (
        <pre className="overflow-x-auto rounded-md bg-surface-sunken p-3 font-mono text-small whitespace-pre-wrap break-all">
          {JSON.stringify(value, null, 2)}
        </pre>
      ) : (
        <p className="text-small text-text-muted">{empty}</p>
      )}
    </section>
  );
}
