'use client';

import { createApiClient, storeApi } from '@commerce/api-client';

/**
 * Browser API client of the storefront: same-origin requests (forwarded to the backend), the storefront CSRF cookie,
 * and a session request to obtain the token before the first change. No credentials are kept in the browser beyond
 * the HttpOnly session cookie the backend sets.
 */
export const storefrontClient = createApiClient({ csrfBootstrapPath: '/store/session' });
export const store = storeApi(storefrontClient);
