import type { AuditPage } from '@commerce/api-client';
import { Badge, EmptyState } from '@commerce/ui';
import type { Metadata } from 'next';
import Link from 'next/link';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { formatDateTime, humanize } from '@/lib/format';
import { hasAny } from '@/lib/navigation';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Audit'))('title') };
}

const OUTCOMES = ['SUCCESS', 'FAILURE', 'DENIED'] as const;

interface Props {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}

function param(value: string | string[] | undefined, pattern: RegExp): string | undefined {
  return typeof value === 'string' && pattern.test(value.trim()) ? value.trim() : undefined;
}

/** A calendar day in Cambodia time (UTC+7, no daylight saving) as the instant it starts. */
function dayStart(day: string | undefined, plusDays = 0): string | undefined {
  if (!day) {
    return undefined;
  }
  const start = new Date(`${day}T00:00:00+07:00`);
  if (Number.isNaN(start.getTime())) {
    return undefined;
  }
  start.setUTCDate(start.getUTCDate() + plusDays);
  return start.toISOString();
}

/**
 * SCR-A-027 Audit log: newest first, filtered by period, action, record, and outcome, one page at a time (cursor).
 * Records of the reviewer's own actions are not shown to them (PG-AUD); the page says so.
 */
export default async function AuditPageView({ searchParams }: Props) {
  const t = await getTranslations('Audit');
  const { me } = await requireStaff();
  if (!hasAny(me.permissions, 'AUDIT_VIEW')) {
    return <AccessDenied />;
  }
  const query = await searchParams;
  const day = /^\d{4}-\d{2}-\d{2}$/;
  const from = param(query.from, day);
  const to = param(query.to, day);
  const action = param(query.action, /^[A-Z_]{1,80}$/);
  const resourceType = param(query.resourceType, /^[A-Z_]{1,80}$/);
  const resourceId = param(query.resourceId, /^[\w.:-]{1,200}$/);
  const outcome = OUTCOMES.find((o) => o === query.outcome);
  const cursor = param(query.cursor, /^\d{1,19}$/);
  const result = await load<AuditPage>('/admin/audit-records', {
    from: dayStart(from),
    to: dayStart(to, 1),
    action,
    resourceType,
    resourceId,
    outcome,
    cursor,
    size: 50,
  });
  if (!result.ok) {
    return <AccessDenied />;
  }
  const filters = new URLSearchParams();
  for (const [key, value] of Object.entries({
    from,
    to,
    action,
    resourceType,
    resourceId,
    outcome,
  })) {
    if (value) filters.set(key, value);
  }
  const withCursor = (next: string) => {
    const params = new URLSearchParams(filters);
    params.set('cursor', next);
    return `/audit?${params.toString()}`;
  };
  const filtered = filters.size > 0;

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('intro')}</p>
      </div>
      <form
        role="search"
        aria-label={t('filters')}
        method="get"
        className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3"
      >
        <label className="flex flex-col gap-1 text-label">
          {t('from')}
          <input
            type="date"
            name="from"
            defaultValue={from}
            className="min-h-control-sm rounded-md border border-border-strong px-2"
          />
        </label>
        <label className="flex flex-col gap-1 text-label">
          {t('to')}
          <input
            type="date"
            name="to"
            defaultValue={to}
            className="min-h-control-sm rounded-md border border-border-strong px-2"
          />
        </label>
        <label className="flex flex-col gap-1 text-label">
          {t('outcome')}
          <select
            name="outcome"
            defaultValue={outcome ?? ''}
            className="min-h-control-sm rounded-md border border-border-strong px-2"
          >
            <option value="">{t('anyOutcome')}</option>
            {OUTCOMES.map((o) => (
              <option key={o} value={o}>
                {t(`outcomes.${o}`)}
              </option>
            ))}
          </select>
        </label>
        <label className="flex flex-col gap-1 text-label">
          {t('action')}
          <input
            name="action"
            defaultValue={action}
            placeholder="STAFF_DEACTIVATED"
            pattern="[A-Z_]+"
            maxLength={80}
            className="min-h-control-sm rounded-md border border-border-strong px-3 font-mono"
          />
        </label>
        <label className="flex flex-col gap-1 text-label">
          {t('resourceType')}
          <input
            name="resourceType"
            defaultValue={resourceType}
            placeholder="STAFF_ACCOUNT"
            pattern="[A-Z_]+"
            maxLength={80}
            className="min-h-control-sm rounded-md border border-border-strong px-3 font-mono"
          />
        </label>
        <label className="flex flex-col gap-1 text-label">
          {t('resourceId')}
          <input
            name="resourceId"
            defaultValue={resourceId}
            maxLength={200}
            className="min-h-control-sm rounded-md border border-border-strong px-3 font-mono"
          />
        </label>
        <div className="flex flex-wrap items-end gap-2">
          <button
            type="submit"
            className="min-h-control-sm rounded-md border border-brand-primary px-3 text-button-sm text-brand-primary hover:bg-brand-primary-subtle"
          >
            {t('apply')}
          </button>
          {filtered ? (
            <Link href="/audit" className="text-small text-text-link underline">
              {t('clear')}
            </Link>
          ) : null}
        </div>
      </form>
      <p className="text-small text-text-muted">{t('ownExcluded')}</p>

      {result.data.items.length === 0 ? (
        <EmptyState title={filtered ? t('emptyFiltered') : t('empty')} />
      ) : (
        <div className="overflow-x-auto rounded-lg border border-border-default">
          <table className="w-full min-w-[44rem] text-body">
            <caption className="sr-only">{t('tableCaption')}</caption>
            <thead className="bg-surface-sunken text-label text-text-secondary">
              <tr>
                <th scope="col" className="px-3 py-2 text-start">
                  {t('when')}
                </th>
                <th scope="col" className="px-3 py-2 text-start">
                  {t('who')}
                </th>
                <th scope="col" className="px-3 py-2 text-start">
                  {t('action')}
                </th>
                <th scope="col" className="px-3 py-2 text-start">
                  {t('record')}
                </th>
                <th scope="col" className="px-3 py-2 text-start">
                  {t('outcome')}
                </th>
              </tr>
            </thead>
            <tbody>
              {result.data.items.map((record) => (
                <tr key={record.id} className="border-t border-border-default align-top">
                  <td className="px-3 py-2 text-small whitespace-nowrap">
                    <Link href={`/audit/${record.id}`} className="text-text-link underline">
                      {formatDateTime(record.occurredAt)}
                    </Link>
                  </td>
                  <td className="px-3 py-2 text-small">
                    {record.actorName ?? t(`actorTypes.${record.actorType}`)}
                  </td>
                  <td className="px-3 py-2 text-small">{humanize(record.action)}</td>
                  <td className="px-3 py-2 text-small">
                    {humanize(record.resourceType)}
                    {record.resourceId ? (
                      <span className="block font-mono text-caption text-text-muted break-all">
                        {record.resourceId}
                      </span>
                    ) : null}
                  </td>
                  <td className="px-3 py-2">
                    <Badge
                      tone={
                        record.outcome === 'SUCCESS'
                          ? 'success'
                          : record.outcome === 'DENIED'
                            ? 'warning'
                            : 'error'
                      }
                    >
                      {t(`outcomes.${record.outcome}`)}
                    </Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <nav aria-label={t('pages')} className="flex flex-wrap gap-4">
        {cursor ? (
          <Link
            href={`/audit${filters.size ? `?${filters.toString()}` : ''}`}
            className="text-text-link underline"
          >
            {t('newest')}
          </Link>
        ) : null}
        {result.data.nextCursor ? (
          <Link href={withCursor(result.data.nextCursor)} className="text-text-link underline">
            {t('older')}
          </Link>
        ) : null}
      </nav>
    </div>
  );
}
