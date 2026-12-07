import { hasLocale } from 'next-intl';
import createMiddleware from 'next-intl/middleware';
import { NextResponse, type NextRequest } from 'next/server';

import { LOCALE_COOKIE, routing } from './i18n/routing';

const intl = createMiddleware(routing);

/**
 * Sends addresses without a language to the stored language, or Khmer on a first visit (FR-LOC-002), then lets
 * next-intl handle localized routes.
 */
export default function proxy(request: NextRequest) {
  const { pathname } = request.nextUrl;
  const first = pathname.split('/')[1];
  if (!hasLocale(routing.locales, first)) {
    const stored = request.cookies.get(LOCALE_COOKIE)?.value;
    const locale = hasLocale(routing.locales, stored) ? stored : routing.defaultLocale;
    const url = request.nextUrl.clone();
    url.pathname = `/${locale}${pathname === '/' ? '' : pathname}`;
    return NextResponse.redirect(url, 307);
  }
  return intl(request);
}

export const config = {
  // Everything except the API (proxied to the backend), Next.js internals, and files with an extension.
  matcher: ['/((?!api/|_next/|_vercel/|.*\\..*).*)'],
};
