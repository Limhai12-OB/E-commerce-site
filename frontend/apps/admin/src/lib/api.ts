'use client';

import { ADMIN_CSRF_COOKIE, adminApi, createApiClient } from '@commerce/api-client';

/** Dispatched after every API response, so the session timer knows the session was used. */
export const ACTIVITY_EVENT = 'admin:activity';
/** Dispatched when the backend answers 401: the staff session is gone. */
export const UNAUTHORIZED_EVENT = 'admin:unauthorized';

const trackingFetch: typeof fetch = async (input, init) => {
  const response = await fetch(input, init);
  if (typeof window !== 'undefined') {
    window.dispatchEvent(new Event(ACTIVITY_EVENT));
  }
  return response;
};

/**
 * Browser API client of the dashboard: same-origin requests (forwarded to the backend), the dashboard's own CSRF
 * cookie, and the session summary to obtain the token. No credential is stored in the browser: the staff session is
 * an HttpOnly cookie, and nothing about it is cached here.
 */
export const adminClient = createApiClient({
  fetch: trackingFetch,
  csrfCookie: ADMIN_CSRF_COOKIE,
  csrfBootstrapPath: '/admin/auth/session',
  onUnauthorized: () => {
    if (typeof window !== 'undefined') {
      window.dispatchEvent(new Event(UNAUTHORIZED_EVENT));
    }
  },
});

export const admin = adminApi(adminClient);

/** A fresh Idempotency-Key for one create action (kept while the form is open, so a retry repeats safely). */
export function newIdempotencyKey(): string {
  return `ui-${crypto.randomUUID()}`;
}
