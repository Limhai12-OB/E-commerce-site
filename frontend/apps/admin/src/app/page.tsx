import { useTranslations } from 'next-intl';
import { Suspense } from 'react';

import { BackendStatus } from '@/components/BackendStatus';

/** SCR-A-002 placeholder for Task 13: no worklists, counts, or business data until the backend provides them. */
export default function OverviewPage() {
  const t = useTranslations('Overview');
  return (
    <div className="flex max-w-admin-form flex-col gap-6">
      <h1 className="text-heading-page">{t('title')}</h1>
      <p className="text-body text-text-secondary">{t('intro')}</p>
      <section aria-labelledby="status-title" className="flex flex-col gap-3">
        <h2 id="status-title" className="text-heading-section">
          {t('statusTitle')}
        </h2>
        <Suspense fallback={<p className="h-12 animate-pulse rounded-md bg-surface-sunken" />}>
          <BackendStatus />
        </Suspense>
      </section>
    </div>
  );
}
