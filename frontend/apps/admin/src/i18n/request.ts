import { getRequestConfig } from 'next-intl/server';

/**
 * The dashboard is in English for Release 1 and keeps every text in message files so that it can be localized later
 * (SEL-34; FR-LOC-009).
 */
export const DASHBOARD_LOCALE = 'en';

export default getRequestConfig(async () => ({
  locale: DASHBOARD_LOCALE,
  messages: (await import('../../messages/en.json')).default,
  timeZone: 'Asia/Phnom_Penh',
}));
