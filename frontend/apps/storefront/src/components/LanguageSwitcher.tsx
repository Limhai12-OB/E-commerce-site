'use client';

import { useLocale, useTranslations } from 'next-intl';

import { Link, usePathname } from '@/i18n/navigation';
import { routing } from '@/i18n/routing';
import { rememberLocale } from '@/lib/locale-cookie';

/** Each language is named in its own script (CMP-08; NFR-ACC-009). No flags. */
const LANGUAGE_NAMES = { km: 'ខ្មែរ', en: 'English' } as const satisfies Record<
  (typeof routing.locales)[number],
  string
>;

/**
 * CMP-08 Language switcher: links to the current page in each language. Choosing a language remembers it in a
 * first-party preference cookie, so that `/` opens in that language next time (FR-LOC-002).
 */
export function LanguageSwitcher({ className }: { className?: string }) {
  const t = useTranslations('LanguageSwitcher');
  const current = useLocale();
  const pathname = usePathname();

  return (
    <nav aria-label={t('label')} className={className}>
      <ul className="flex items-center gap-1">
        {routing.locales.map((locale) => {
          const isCurrent = locale === current;
          return (
            <li key={locale}>
              <Link
                href={pathname}
                locale={locale}
                lang={locale}
                hrefLang={locale}
                aria-current={isCurrent ? 'true' : undefined}
                onClick={() => rememberLocale(locale)}
                className={
                  'inline-flex min-h-touch-min items-center gap-1 rounded-md px-3 text-label ' +
                  (isCurrent
                    ? 'bg-brand-primary-subtle text-brand-primary'
                    : 'text-text-secondary hover:bg-surface-sunken hover:text-text-primary')
                }
              >
                {isCurrent ? (
                  <svg
                    aria-hidden="true"
                    viewBox="0 0 20 20"
                    className="size-icon-sm"
                    fill="currentColor"
                  >
                    <path d="M7.7 13.6 4.1 10l-1.2 1.2 4.8 4.8L17.1 6.6l-1.2-1.2z" />
                  </svg>
                ) : null}
                {LANGUAGE_NAMES[locale]}
                {isCurrent ? <span className="sr-only">{t('current')}</span> : null}
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
