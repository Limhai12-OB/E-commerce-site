import type { ApprovalQueue, ApprovalView, Page } from '@commerce/api-client';
import { EmptyState, Pagination } from '@commerce/ui';
import type { Metadata } from 'next';
import Link from 'next/link';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { ApprovalStateBadge } from '@/components/approvals/ApprovalStateBadge';
import { formatDateTime, humanize } from '@/lib/format';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Approvals'))('title') };
}

const QUEUES: ApprovalQueue[] = ['AWAITING_MY_DECISION', 'AWAITING_EXECUTION', 'MINE', 'ALL'];

interface Props {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}

/** SCR-A-020 Approval requests, in queues: waiting for my decision, approved and waiting to be carried out, mine, all. */
export default async function ApprovalsPage({ searchParams }: Props) {
  const t = await getTranslations('Approvals');
  await requireStaff();
  const query = await searchParams;
  const queue = QUEUES.find((q) => q === query.queue) ?? 'AWAITING_MY_DECISION';
  const page = Math.max(0, Number(typeof query.page === 'string' ? query.page : 0) || 0);
  const list = await load<Page<ApprovalView>>('/admin/approvals', { queue, page, size: 25 });
  if (!list.ok) {
    return <AccessDenied />;
  }
  const info = list.data.page;
  const href = (q: ApprovalQueue, n = 0) => `/approvals?queue=${q}${n > 0 ? `&page=${n}` : ''}`;

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('intro')}</p>
      </div>
      <nav aria-label={t('queues')}>
        <ul className="flex flex-wrap gap-1 border-b border-border-default">
          {QUEUES.map((q) => (
            <li key={q}>
              <Link
                href={href(q)}
                aria-current={q === queue ? 'page' : undefined}
                className={
                  'inline-flex min-h-control-sm items-center border-b-2 px-3 text-label ' +
                  (q === queue
                    ? 'border-brand-primary text-brand-primary'
                    : 'border-transparent text-text-secondary hover:text-text-primary')
                }
              >
                {t(`queue.${q}`)}
              </Link>
            </li>
          ))}
        </ul>
      </nav>
      {list.data.items.length === 0 ? (
        <EmptyState title={t(`empty.${queue}`)} />
      ) : (
        <ul className="flex flex-col gap-2">
          {list.data.items.map((request) => (
            <li
              key={request.id}
              className="flex flex-col gap-1 rounded-lg border border-border-default bg-surface-default p-4"
            >
              <div className="flex flex-wrap items-center gap-2">
                <Link
                  href={`/approvals/${request.id}`}
                  className="text-body-strong text-text-link underline"
                >
                  {t.has(`operation.${request.operationType}` as 'operation.ACCESS_GRANT')
                    ? t(`operation.${request.operationType}` as 'operation.ACCESS_GRANT')
                    : humanize(request.operationType)}
                </Link>
                <ApprovalStateBadge state={request.state} />
              </div>
              <p className="text-small text-text-secondary">
                {t('requestedBy', {
                  name: request.requestedBy.name ?? '—',
                  date: formatDateTime(request.requestedAt),
                })}
              </p>
              <p className="text-small">{request.reason}</p>
            </li>
          ))}
        </ul>
      )}
      {info.totalPages > 1 ? (
        <Pagination
          label={t('pages')}
          status={t('pageStatus', { page: info.number + 1, total: info.totalPages })}
          previous={
            info.number > 0
              ? { href: href(queue, info.number - 1), label: t('previous') }
              : undefined
          }
          next={
            info.number + 1 < info.totalPages
              ? { href: href(queue, info.number + 1), label: t('next') }
              : undefined
          }
          LinkComponent={Link}
        />
      ) : null}
    </div>
  );
}
