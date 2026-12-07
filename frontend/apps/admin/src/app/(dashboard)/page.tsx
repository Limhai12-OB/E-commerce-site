import type { ApprovalView, Page } from '@commerce/api-client';
import { Alert } from '@commerce/ui';
import Link from 'next/link';
import { getTranslations } from 'next-intl/server';
import { Suspense } from 'react';

import { BackendStatus } from '@/components/BackendStatus';
import { hasAny } from '@/lib/navigation';
import { load, requireStaff } from '@/lib/server-api';

/**
 * SCR-A-002 Dashboard overview. Only real figures: the approval requests waiting for this staff member. Order,
 * fulfillment, and inventory counts appear with their milestones; nothing is invented meanwhile.
 */
export default async function OverviewPage() {
  const t = await getTranslations('Overview');
  const { me } = await requireStaff();
  const canApprove = hasAny(me.permissions, 'ACCESS_APPROVE');
  const canExecute = hasAny(me.permissions, 'STAFF_MANAGE');
  const [awaiting, toExecute] = await Promise.all([
    canApprove
      ? load<Page<ApprovalView>>('/admin/approvals', { queue: 'AWAITING_MY_DECISION', size: 1 })
      : null,
    canExecute
      ? load<Page<ApprovalView>>('/admin/approvals', { queue: 'AWAITING_EXECUTION', size: 1 })
      : null,
  ]);

  return (
    <div className="flex max-w-admin-form flex-col gap-6">
      <div className="flex flex-col gap-1">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('welcome', { name: me.fullName })}</p>
      </div>
      {!me.secondFactor.enrolled ? (
        <Alert tone="info" live="none">
          {t('secondFactorOptional')}{' '}
          <Link href="/second-factor-enrollment" className="text-text-link underline">
            {t('secondFactorSetUp')}
          </Link>
        </Alert>
      ) : null}
      <section aria-labelledby="needs-action" className="flex flex-col gap-3">
        <h2 id="needs-action" className="text-heading-section">
          {t('needsAction')}
        </h2>
        {awaiting?.ok || toExecute?.ok ? (
          <ul className="grid gap-3 sm:grid-cols-2">
            {awaiting?.ok ? (
              <Tile
                href="/approvals?queue=AWAITING_MY_DECISION"
                label={t('awaitingDecision')}
                count={awaiting.data.page.totalElements}
              />
            ) : null}
            {toExecute?.ok ? (
              <Tile
                href="/approvals?queue=AWAITING_EXECUTION"
                label={t('awaitingExecution')}
                count={toExecute.data.page.totalElements}
              />
            ) : null}
          </ul>
        ) : (
          <p className="text-body text-text-secondary">{t('nothingYet')}</p>
        )}
        <p className="text-small text-text-muted">{t('later')}</p>
      </section>
      <section aria-labelledby="status-title" className="flex flex-col gap-3">
        <h2 id="status-title" className="text-heading-section">
          {t('statusTitle')}
        </h2>
        <Suspense
          fallback={
            <p className="h-12 animate-pulse rounded-md bg-surface-sunken motion-reduce:animate-none" />
          }
        >
          <BackendStatus />
        </Suspense>
      </section>
    </div>
  );
}

function Tile({ href, label, count }: { href: string; label: string; count: number }) {
  return (
    <li>
      <Link
        href={href}
        className="flex flex-col gap-1 rounded-lg border border-border-default bg-surface-default p-4 shadow-sm hover:border-brand-primary"
      >
        <span className="text-display text-text-primary">{count}</span>
        <span className="text-label text-text-secondary">{label}</span>
      </Link>
    </li>
  );
}
