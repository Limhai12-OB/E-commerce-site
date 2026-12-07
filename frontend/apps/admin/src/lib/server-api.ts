import 'server-only';

import {
  adminApi,
  createApiClient,
  isApiError,
  type ApiClient,
  type StaffMe,
  type StaffSession,
} from '@commerce/api-client';
import { cookies, headers } from 'next/headers';
import { redirect } from 'next/navigation';
import { cache } from 'react';

import { backendInternalUrl } from './backend';

/** API client for server components: the staff member's cookies go to the backend, which decides everything. */
export const serverClient = cache(async (): Promise<ApiClient> => {
  const cookieHeader = (await cookies()).toString();
  return createApiClient({
    baseUrl: backendInternalUrl(),
    headers: cookieHeader ? { cookie: cookieHeader } : {},
  });
});

export interface StaffContext {
  session: StaffSession;
  me: StaffMe | null;
}

/** The current staff session and, for a full session, the staff member with their effective permissions. */
export const staffContext = cache(async (): Promise<StaffContext> => {
  const api = adminApi(await serverClient());
  const session = await api.session();
  if (!session.authenticated || session.stage !== 'FULL') {
    return { session, me: null };
  }
  try {
    return { session, me: await api.me() };
  } catch (error) {
    if (isApiError(error) && (error.status === 401 || error.status === 403)) {
      return { session: { ...session, authenticated: false, stage: null }, me: null };
    }
    throw error;
  }
});

/** The requested dashboard path (set by the proxy), to come back to after signing in. */
export async function currentPath(): Promise<string> {
  return (await headers()).get('x-admin-path') ?? '/';
}

/**
 * Server-side guard of every dashboard page (the backend stays authoritative for each request it serves): no session
 * goes to sign-in, a session waiting for its second factor goes to that step, one that must enrol goes to enrollment.
 */
export async function requireStaff(): Promise<StaffContext & { me: StaffMe }> {
  const context = await staffContext();
  if (context.me) {
    return context as StaffContext & { me: StaffMe };
  }
  if (context.session.authenticated && context.session.stage === 'SECOND_FACTOR') {
    redirect('/sign-in/second-factor');
  }
  if (context.session.authenticated && context.session.stage === 'ENROLLMENT') {
    redirect('/second-factor-enrollment');
  }
  const next = await currentPath();
  redirect(next && next !== '/' ? `/sign-in?next=${encodeURIComponent(next)}` : '/sign-in');
}

export type Loaded<T> =
  { ok: true; data: T; etag: string | undefined } | { ok: false; status: 403 | 404 };

/**
 * Reads a dashboard resource for a page. Refusals become states the page renders (access denied, not found); an
 * ended session sends the staff member to sign in.
 */
export async function load<T>(
  path: string,
  query?: Record<string, string | number | undefined>,
): Promise<Loaded<T>> {
  const client = await serverClient();
  try {
    const response = await client.exchange<T>(path, query ? { query } : {});
    return { ok: true, data: response.data, etag: response.etag };
  } catch (error) {
    if (isApiError(error)) {
      if (error.status === 401) {
        redirect(`/sign-in?notice=expired&next=${encodeURIComponent(await currentPath())}`);
      }
      if (error.status === 403 || error.status === 404) {
        return { ok: false, status: error.status };
      }
    }
    throw error;
  }
}
