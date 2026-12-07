import { useTranslations } from 'next-intl';

import { LanguageSwitcher } from './LanguageSwitcher';

/** Footer: business details, help pages, and policies appear only once configured (INFORMATION_ARCHITECTURE.md 4.1). */
export function SiteFooter() {
  const t = useTranslations('Footer');
  return (
    <footer
      aria-label={t('label')}
      className="mt-auto border-t border-border-default bg-surface-default"
    >
      <div className="mx-auto flex max-w-storefront flex-col gap-4 px-4 py-8 md:flex-row md:items-start md:justify-between md:px-6 lg:px-8">
        <div className="flex flex-col gap-2">
          <p className="text-small text-text-secondary">{t('pending')}</p>
          <p className="text-small text-text-muted">{t('development')}</p>
        </div>
        <LanguageSwitcher />
      </div>
    </footer>
  );
}
