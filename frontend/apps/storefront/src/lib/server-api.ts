import 'server-only';

import { createApiClient, isApiError, storeApi, type CustomerAccount } from '@commerce/api-client';
import { cookies } from 'next/headers';

import { backendInternalUrl } from './backend';

/** Calls the backend from the server with the visitor's cookies (read-only requests: no CSRF token is involved). */
async function serverStore() {
  const cookieHeader = (await cookies()).toString();
  return storeApi(
    createApiClient({
      baseUrl: backendInternalUrl(),
      headers: cookieHeader ? { cookie: cookieHeader } : {},
    }),
  );
}

/** The signed-in customer's account with its version, or null when there is no valid customer session. */
export async function readAccount(): Promise<{ account: CustomerAccount; etag: string } | null> {
  try {
    const response = await (await serverStore()).account();
    return { account: response.data, etag: response.etag ?? `"v${response.data.version}"` };
  } catch (error) {
    if (isApiError(error) && (error.status === 401 || error.status === 403)) {
      return null;
    }
    throw error;
  }
}
