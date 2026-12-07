import { useTranslations } from 'next-intl';

import { Link } from '@/i18n/navigation';

import { AccountNav } from './AccountNav';
import { LanguageSwitcher } from './LanguageSwitcher';

/**
 * Storefront header for Task 13: business identity placeholder (UBD-37), development marker, and language switcher.
 * Account entry since Task 14. Category menu, search, Track order, and cart arrive with their milestones (INFORMATION_ARCHITECTURE.md 4.1).
 */
export function SiteHeader() {
  const t = useTranslations('Header');
  return (
    <header className="sticky top-0 z-(--z-header) border-b border-border-default bg-surface-default">
      <a
        href="#main"
        className="sr-only focus:not-sr-only focus:absolute focus:start-4 focus:top-2 focus:rounded-md focus:bg-surface-default focus:px-4 focus:py-2 focus:shadow-md"
      >
        {t('skipToContent')}
      </a>
      <div className="mx-auto flex min-h-header-storefront-mobile max-w-storefront flex-wrap items-center justify-between gap-2 px-4 md:min-h-header-storefront-desktop md:px-6 lg:px-8">
        <div className="flex items-center gap-3">
          <Link href="/" className="text-heading-subsection text-brand-secondary">
            {t('identity')}
          </Link>
          <span className="rounded-sm bg-status-warning-subtle px-2 text-caption text-status-warning">
            {t('developmentBadge')}
          </span>
        </div>
        <div className="flex flex-wrap items-center gap-1">
          <AccountNav />
          <LanguageSwitcher />
        </div>
      </div>
    </header>
  );
}
