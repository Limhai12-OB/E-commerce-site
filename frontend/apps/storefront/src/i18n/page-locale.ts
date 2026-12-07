import 'server-only';

import { notFound } from 'next/navigation';
import { hasLocale } from 'next-intl';
import { setRequestLocale } from 'next-intl/server';

import { routing } from './routing';

export type StorefrontLocale = (typeof routing.locales)[number];

/** The page's language from its route; unknown languages render not-found. Also enables static rendering hints. */
export async function pageLocale(params: Promise<{ locale: string }>): Promise<StorefrontLocale> {
  const { locale } = await params;
  if (!hasLocale(routing.locales, locale)) {
    notFound();
  }
  setRequestLocale(locale);
  return locale;
}
