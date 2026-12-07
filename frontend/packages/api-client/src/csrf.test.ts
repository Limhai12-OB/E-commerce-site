import { describe, expect, it, vi } from 'vitest';

import { adminApi, etagOf, storeApi } from './contracts';
import { createApiClient } from './client';
import { ApiError } from './errors';

function problem(status: number, code: string) {
  return new Response(JSON.stringify({ status, code, title: code }), {
    status,
    headers: { 'Content-Type': 'application/problem+json' },
  });
}

function ok(body?: unknown, headers: Record<string, string> = {}) {
  return body === undefined
    ? new Response(null, { status: 204 })
    : new Response(JSON.stringify(body), {
        status: 200,
        headers: { 'Content-Type': 'application/json', ...headers },
      });
}

describe('CSRF handling', () => {
  it('fetches a token before the first unsafe request when none is present', async () => {
    let token: string | undefined;
    const fetch = vi.fn<typeof globalThis.fetch>(async (input) => {
      if (String(input).endsWith('/admin/auth/session')) {
        token = 'fresh';
        return ok({ authenticated: false });
      }
      return ok();
    });
    const client = createApiClient({
      fetch,
      csrfToken: () => token,
      csrfBootstrapPath: '/admin/auth/session',
    });
    await client.post('/admin/auth/sessions', { email: 'a@example.test', password: 'x' });
    expect(fetch).toHaveBeenCalledTimes(2);
    expect(String(fetch.mock.calls[0]?.[0])).toBe('/api/v1/admin/auth/session');
    expect(new Headers(fetch.mock.calls[1]?.[1]?.headers).get('X-XSRF-TOKEN')).toBe('fresh');
  });

  it('retries once with a fresh token when the server refuses the token', async () => {
    let token = 'stale';
    const responses = [problem(403, 'CSRF_TOKEN_INVALID'), ok({}), ok()];
    const fetch = vi.fn<typeof globalThis.fetch>(async (input) => {
      if (String(input).endsWith('/store/session')) {
        token = 'renewed';
      }
      return responses.shift() ?? ok();
    });
    const client = createApiClient({
      fetch,
      csrfToken: () => token,
      csrfBootstrapPath: '/store/session',
    });
    await client.post('/store/auth/sessions', {});
    expect(fetch).toHaveBeenCalledTimes(3);
    expect(new Headers(fetch.mock.calls[2]?.[1]?.headers).get('X-XSRF-TOKEN')).toBe('renewed');
  });

  it('does not retry other refusals', async () => {
    const fetch = vi.fn<typeof globalThis.fetch>(async () => problem(403, 'FORBIDDEN'));
    const client = createApiClient({ fetch, csrfToken: () => 't', csrfBootstrapPath: '/s' });
    await expect(client.post('/admin/staff', {})).rejects.toMatchObject({ code: 'FORBIDDEN' });
    expect(fetch).toHaveBeenCalledTimes(1);
  });

  it('reads the audience-specific cookie', async () => {
    vi.stubGlobal('document', { cookie: 'XSRF-TOKEN=store; ADM-XSRF-TOKEN=admin' });
    const fetch = vi.fn<typeof globalThis.fetch>(async () => ok());
    const client = createApiClient({ fetch, csrfCookie: 'ADM-XSRF-TOKEN' });
    await client.delete('/admin/auth/sessions/current');
    expect(new Headers(fetch.mock.calls[0]?.[1]?.headers).get('X-XSRF-TOKEN')).toBe('admin');
    vi.unstubAllGlobals();
  });
});

describe('request headers and responses', () => {
  it('sends If-Match and a merge-patch body for PATCH, and returns the ETag', async () => {
    const fetch = vi.fn<typeof globalThis.fetch>(async () => ok({ version: 3 }, { ETag: '"v3"' }));
    const store = storeApi(createApiClient({ fetch, csrfToken: () => 't' }));
    const response = await store.updateAccount({ fullName: 'Sok Dara' }, '"v2"');
    const headers = new Headers(fetch.mock.calls[0]?.[1]?.headers);
    expect(headers.get('If-Match')).toBe('"v2"');
    expect(headers.get('Content-Type')).toBe('application/merge-patch+json');
    expect(response.etag).toBe('"v3"');
  });

  it('sends the Idempotency-Key for staff creation', async () => {
    const fetch = vi.fn<typeof globalThis.fetch>(async () => ok({ staff: {} }));
    const admin = adminApi(createApiClient({ fetch, csrfToken: () => 't' }));
    await admin.createStaff('a@example.test', 'A', 'key-0123456789abcdef');
    expect(new Headers(fetch.mock.calls[0]?.[1]?.headers).get('Idempotency-Key')).toBe(
      'key-0123456789abcdef',
    );
  });

  it('formats versions as the backend ETag', () => {
    expect(etagOf(7)).toBe('"v7"');
  });

  it('reports 401 responses to the unauthorized hook and still rejects', async () => {
    const onUnauthorized = vi.fn();
    const fetch = vi.fn<typeof globalThis.fetch>(async () => problem(401, 'SESSION_EXPIRED'));
    const client = createApiClient({ fetch, onUnauthorized });
    await expect(client.get('/admin/me')).rejects.toBeInstanceOf(ApiError);
    expect(onUnauthorized).toHaveBeenCalledWith(
      expect.objectContaining({ code: 'SESSION_EXPIRED' }),
    );
  });
});
