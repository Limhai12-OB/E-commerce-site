import { LOCALE_COOKIE } from '@/i18n/routing';

const ONE_YEAR_SECONDS = 60 * 60 * 24 * 365;

/**
 * Remembers the chosen storefront language so that `/` opens in it next time (FR-LOC-002). A first-party preference
 * cookie only: no personal data. SameSite=Lax; Secure when served over HTTPS.
 */
export function rememberLocale(locale: string): void {
  const secure = window.location.protocol === 'https:' ? '; Secure' : '';
  document.cookie = `${LOCALE_COOKIE}=${encodeURIComponent(locale)}; Path=/; Max-Age=${ONE_YEAR_SECONDS}; SameSite=Lax${secure}`;
}
