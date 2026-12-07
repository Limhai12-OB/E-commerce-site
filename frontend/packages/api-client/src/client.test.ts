import { describe, expect, it, vi } from 'vitest';

import { createApiClient, CSRF_HEADER } from './client';
import { ApiError } from './errors';

function jsonResponse(
  status: number,
  body: unknown,
  contentType = 'application/json',
  headers: Record<string, string> = {},
) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': contentType, ...headers },
  });
}

function setup(response: Response | (() => Promise<Response>), csrf = 'csrf-token') {
  const fetch = vi.fn<typeof globalThis.fetch>(() =>
    typeof response === 'function' ? response() : Promise.resolve(response),
  );
  const client = createApiClient({
    fetch,
    csrfToken: () => csrf,
    correlationId: () => 'corr-00000001',
  });
  return { client, fetch };
}

function sentRequest(fetch: ReturnType<typeof setup>['fetch']) {
  const [url, init] = fetch.mock.calls[0] ?? [];
  return { url: String(url), init: init ?? {}, headers: new Headers(init?.headers) };
}

describe('createApiClient', () => {
  it('sends same-origin JSON requests under /api/v1 with a correlation id', async () => {
    const { client, fetch } = setup(jsonResponse(200, { ok: true }));
    await expect(
      client.get('/public/ping', { query: { page: 2, missing: undefined } }),
    ).resolves.toEqual({ ok: true });

    const { url, init, headers } = sentRequest(fetch);
    expect(url).toBe('/api/v1/public/ping?page=2');
    expect(init.credentials).toBe('same-origin');
    expect(init.method).toBe('GET');
    expect(headers.get('X-Request-Id')).toBe('corr-00000001');
    expect(headers.has(CSRF_HEADER)).toBe(false);
  });

  it('adds the CSRF header and a JSON body to unsafe methods', async () => {
    const { client, fetch } = setup(new Response(null, { status: 204 }));
    await expect(client.post('/store/cart/lines', { quantity: 1 })).resolves.toBeUndefined();

    const { init, headers } = sentRequest(fetch);
    expect(headers.get(CSRF_HEADER)).toBe('csrf-token');
    expect(headers.get('Content-Type')).toBe('application/json');
    expect(init.body).toBe('{"quantity":1}');
  });

  it('accepts a success without a body, such as 202 Accepted (found by the end-to-end tests)', async () => {
    const { client } = setup(new Response(null, { status: 202 }));
    await expect(client.post('/store/auth/registrations', {})).resolves.toBeUndefined();
  });

  it('still reports a success body that is not JSON', async () => {
    const { client } = setup(new Response('<html>', { status: 200 }));
    await expect(client.get('/store/session')).rejects.toMatchObject({ kind: 'invalid-response' });
  });

  it('uses an internal base URL for server-side requests', async () => {
    const fetch = vi.fn<typeof globalThis.fetch>(() => Promise.resolve(jsonResponse(200, {})));
    await createApiClient({ fetch, baseUrl: 'http://backend:8080/' }).get('/public/ping');
    expect(String(fetch.mock.calls[0]?.[0])).toBe('http://backend:8080/api/v1/public/ping');
  });

  it('rejects paths that could leave the API origin', async () => {
    const { client } = setup(jsonResponse(200, {}));
    await expect(client.get('//evil.example/x')).rejects.toThrow(TypeError);
    await expect(client.get('public/ping')).rejects.toThrow(TypeError);
  });

  it('turns RFC 9457 problem documents into ApiError with code, fields, and correlation id', async () => {
    const { client } = setup(
      jsonResponse(
        400,
        {
          type: 'urn:commerce:problem:validation-failed',
          title: 'Bad Request',
          status: 400,
          detail: 'The request has invalid fields.',
          code: 'VALIDATION_FAILED',
          correlationId: 'server-corr-1',
          errors: [{ field: 'quantity', code: 'MIN' }],
        },
        'application/problem+json',
      ),
    );
    const error = await client.post('/store/cart/lines', {}).catch((e: unknown) => e);
    expect(error).toBeInstanceOf(ApiError);
    const apiError = error as ApiError;
    expect(apiError.kind).toBe('problem');
    expect(apiError.status).toBe(400);
    expect(apiError.code).toBe('VALIDATION_FAILED');
    expect(apiError.correlationId).toBe('server-corr-1');
    expect(apiError.fieldErrors).toEqual([{ field: 'quantity', code: 'MIN' }]);
    expect(apiError.message).toBe('The request has invalid fields.');
  });

  it('reports error responses without a problem document as http errors', async () => {
    const { client } = setup(
      new Response('<html>Bad gateway</html>', {
        status: 502,
        headers: { 'Content-Type': 'text/html', 'X-Request-Id': 'edge-1' },
      }),
    );
    const error = (await client.get('/public/ping').catch((e: unknown) => e)) as ApiError;
    expect(error.kind).toBe('http');
    expect(error.status).toBe(502);
    expect(error.code).toBe('REQUEST_FAILED');
    expect(error.correlationId).toBe('edge-1');
  });

  it('reports a JSON error body that is not a problem document as an http error', async () => {
    const { client } = setup(jsonResponse(500, { message: 'boom' }));
    const error = (await client.get('/public/ping').catch((e: unknown) => e)) as ApiError;
    expect(error.kind).toBe('http');
    expect(error.problem).toBeUndefined();
  });

  it('reports network failures', async () => {
    const { client } = setup(() => Promise.reject(new TypeError('Failed to fetch')));
    const error = (await client.get('/public/ping').catch((e: unknown) => e)) as ApiError;
    expect(error.kind).toBe('network');
    expect(error.code).toBe('NETWORK_UNAVAILABLE');
    expect(error.correlationId).toBe('corr-00000001');
  });

  it('reports cancellation through AbortSignal', async () => {
    const controller = new AbortController();
    const fetch = vi.fn<typeof globalThis.fetch>(
      (_input, init) =>
        new Promise((_resolve, reject) => {
          init?.signal?.addEventListener('abort', () =>
            reject(new DOMException('Aborted', 'AbortError')),
          );
        }),
    );
    const client = createApiClient({ fetch, csrfToken: () => undefined });
    const pending = client.get('/public/ping', { signal: controller.signal });
    controller.abort();
    const error = (await pending.catch((e: unknown) => e)) as ApiError;
    expect(error.kind).toBe('aborted');
    expect(error.code).toBe('REQUEST_ABORTED');
    expect(fetch.mock.calls[0]?.[1]?.signal).toBe(controller.signal);
  });

  it('reports a success response that is not JSON', async () => {
    const { client } = setup(new Response('not json', { status: 200 }));
    const error = (await client.get('/public/ping').catch((e: unknown) => e)) as ApiError;
    expect(error.kind).toBe('invalid-response');
  });
});
