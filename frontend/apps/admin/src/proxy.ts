import {
  contentSecurityPolicy,
  newNonce,
  pageSecurityHeaders,
  servedOverHttps,
} from '@commerce/config/security';
import { NextResponse, type NextRequest } from 'next/server';

/**
 * Per-request CSP nonce for every dashboard page (Task 14 finding F-01). Authentication is checked by the server
 * layouts against the backend, which stays authoritative; the proxy does not decide access.
 */
export default function proxy(request: NextRequest) {
  const nonce = newNonce();
  const https = servedOverHttps(request.url, process.env.ADMIN_PUBLIC_ORIGIN);
  const csp = contentSecurityPolicy({
    nonce,
    development: process.env.NODE_ENV === 'development',
    https,
  });
  const headers = new Headers(request.headers);
  headers.set('content-security-policy', csp);
  headers.set('x-nonce', nonce);
  // The page being requested, for the sign-in page to return to (server components cannot read the URL).
  headers.set('x-admin-path', request.nextUrl.pathname + request.nextUrl.search);
  const response = NextResponse.next({ request: { headers } });
  response.headers.set('Content-Security-Policy', csp);
  for (const [name, value] of Object.entries(pageSecurityHeaders(https))) {
    response.headers.set(name, value);
  }
  return response;
}

export const config = {
  // Pages only: not the API (proxied to the backend), Next.js internals, or static files.
  matcher: ['/((?!api/|_next/|.*\\..*).*)'],
};
