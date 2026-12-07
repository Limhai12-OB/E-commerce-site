import { defaultStorefrontLocale, storefrontLocales } from '@commerce/validation';
import { defineRouting } from 'next-intl/routing';

/** Cookie that remembers the language the customer chose (a preference, not personal data). */
export const LOCALE_COOKIE = 'NEXT_LOCALE';

/**
 * `/km/...` and `/en/...`; `/` goes to the stored language or Khmer (INFORMATION_ARCHITECTURE.md Section 2,
 * ARCHITECTURE.md Section 11). The browser's Accept-Language is deliberately not used: Khmer is the default.
 */
export const routing = defineRouting({
  locales: storefrontLocales,
  defaultLocale: defaultStorefrontLocale,
  localePrefix: 'always',
  localeDetection: false,
  localeCookie: false,
});
