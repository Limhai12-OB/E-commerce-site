import {
  contentSecurityPolicy,
  forwardRequestHeaders,
  newNonce,
  pageSecurityHeaders,
  servedOverHttps,
} from '@commerce/config/security';
import { hasLocale } from 'next-intl';
import createMiddleware from 'next-intl/middleware';
import { NextResponse, type NextRequest } from 'next/server';

import { LOCALE_COOKIE, routing } from './i18n/routing';

const intl = createMiddleware(routing);

/**
 * Sends addresses without a language to the stored language, or Khmer on a first visit (FR-LOC-002), then lets
 * next-intl handle localized routes. Every page response gets a per-request CSP nonce (Task 14 finding F-01).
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

  const nonce = newNonce();
  const https = servedOverHttps(request.url, process.env.STOREFRONT_PUBLIC_ORIGIN);
  const csp = contentSecurityPolicy({
    nonce,
    development: process.env.NODE_ENV === 'development',
    https,
  });
  const response = intl(request);
  // Next.js takes the nonce for its own scripts from the request's CSP header.
  forwardRequestHeaders(response, request.headers, {
    'content-security-policy': csp,
    'x-nonce': nonce,
  });
  response.headers.set('Content-Security-Policy', csp);
  for (const [name, value] of Object.entries(pageSecurityHeaders(https))) {
    response.headers.set(name, value);
  }
  return response;
}

export const config = {
  // Everything except the API (proxied to the backend), Next.js internals, and files with an extension.
  matcher: ['/((?!api/|_next/|_vercel/|.*\\..*).*)'],
};
