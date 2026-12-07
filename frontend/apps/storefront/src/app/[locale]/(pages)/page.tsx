import { hasLocale, useTranslations } from 'next-intl';
import { setRequestLocale } from 'next-intl/server';
import { Suspense, use } from 'react';

import { BackendStatus } from '@/components/BackendStatus';
import { routing } from '@/i18n/routing';

/**
 * Development landing page (Task 13). Shows no products, prices, or business content: those come from the backend
 * in later milestones. It confirms language, typography, design tokens, and the backend connection.
 */
export default function HomePage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = use(params);
  if (hasLocale(routing.locales, locale)) {
    setRequestLocale(locale);
  }
  const t = useTranslations('Home');

  return (
    <div className="flex max-w-reading flex-col gap-8">
      <section className="flex flex-col gap-3">
        <h1 className="text-display text-text-primary">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('intro')}</p>
      </section>

      <section aria-labelledby="status-title" className="flex flex-col gap-3">
        <h2 id="status-title" className="text-heading-section">
          {t('statusTitle')}
        </h2>
        <Suspense fallback={<p className="h-12 animate-pulse rounded-md bg-surface-sunken" />}>
          <BackendStatus />
        </Suspense>
      </section>

      <section aria-labelledby="typography-title" className="flex flex-col gap-3">
        <h2 id="typography-title" className="text-heading-section">
          {t('typographyTitle')}
        </h2>
        <p className="text-small text-text-muted">{t('typographyHint')}</p>
        <div className="rounded-lg border border-border-default bg-surface-default p-6 shadow-sm">
          <p lang="km" className="text-heading-page">
            {t('typographySample')}
          </p>
          <p lang="km" className="mt-4 text-body">
            {t('typographySample')}
          </p>
        </div>
      </section>
    </div>
  );
}
