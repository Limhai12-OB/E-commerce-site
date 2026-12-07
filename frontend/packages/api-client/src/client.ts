import { problemDetailsSchema } from '@commerce/validation';

import { ApiError } from './errors';

/** Request header carrying the correlation id (backend CorrelationIdFilter). */
export const CORRELATION_HEADER = 'X-Request-Id';
/**
 * Cookies and header of the backend's CSRF protection. Each audience has its own token cookie (the storefront
 * `XSRF-TOKEN`, the dashboard `ADM-XSRF-TOKEN`); both return in the same header.
 */
export const CSRF_COOKIE = 'XSRF-TOKEN';
export const ADMIN_CSRF_COOKIE = 'ADM-XSRF-TOKEN';
export const CSRF_HEADER = 'X-XSRF-TOKEN';
/** Problem code of a missing or wrong CSRF token. */
export const CSRF_INVALID_CODE = 'CSRF_TOKEN_INVALID';
export const API_PREFIX = '/api/v1';

const SAFE_METHODS = new Set(['GET', 'HEAD', 'OPTIONS']);

export type HttpMethod = 'GET' | 'HEAD' | 'OPTIONS' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

export interface ApiClientOptions {
  /**
   * Origin to prefix, without the `/api/v1` path. Leave empty in the browser: requests then go to the same origin and
   * the Next.js server forwards them (FE-002). Server-side code passes the internal backend URL.
   */
  baseUrl?: string;
  /** Replaceable for tests. */
  fetch?: typeof fetch;
  /** Reads the CSRF token for unsafe methods; defaults to the `csrfCookie` cookie in the browser. */
  csrfToken?: () => string | undefined;
  /** Name of the CSRF cookie; `XSRF-TOKEN` by default, `ADM-XSRF-TOKEN` for the dashboard. */
  csrfCookie?: string;
  /**
   * A safe request (path after `/api/v1`) whose response sets the CSRF cookie. Sent before the first unsafe request
   * when no token is present, and once more when the server refuses a token as invalid (for example after the
   * session changed). Without it, unsafe requests go out with whatever token is present.
   */
  csrfBootstrapPath?: string;
  /** Called for every 401 response, for example to send the user to sign in again. */
  onUnauthorized?: (error: ApiError) => void;
  /** Creates a correlation id per request; defaults to crypto.randomUUID(). */
  correlationId?: () => string;
  /** Extra headers for every request, for example `Accept-Language`. */
  headers?: Record<string, string>;
}

export interface RequestOptions {
  method?: HttpMethod;
  /** Serialized as JSON. */
  body?: unknown;
  /** Content type of the JSON body; `application/json` by default (`application/merge-patch+json` for PATCH). */
  contentType?: string;
  /** Version the change applies to (optimistic concurrency): an ETag from an earlier response. */
  ifMatch?: string;
  /** Makes a create request safe to repeat (API_SPECIFICATION.md Section 3.8). */
  idempotencyKey?: string;
  query?: Record<string, string | number | boolean | undefined>;
  headers?: Record<string, string>;
  signal?: AbortSignal;
}

/** A successful response with the headers callers need. */
export interface ApiResponse<T> {
  data: T;
  status: number;
  /** The `ETag` header: the version to send back as `ifMatch`. */
  etag: string | undefined;
  correlationId: string;
}

type BodyOptions = Omit<RequestOptions, 'method' | 'body'>;

export interface ApiClient {
  /** Sends a request to `/api/v1{path}` and returns the parsed JSON body (undefined when there is none, as for 204 or 202). */
  request<T>(path: string, options?: RequestOptions): Promise<T>;
  /** Like `request`, with status, ETag, and correlation id. */
  exchange<T>(path: string, options?: RequestOptions): Promise<ApiResponse<T>>;
  get<T>(path: string, options?: BodyOptions): Promise<T>;
  post<T>(path: string, body?: unknown, options?: BodyOptions): Promise<T>;
  put<T>(path: string, body?: unknown, options?: BodyOptions): Promise<T>;
  patch<T>(path: string, body?: unknown, options?: BodyOptions): Promise<T>;
  delete<T>(path: string, options?: BodyOptions): Promise<T>;
}

export function createApiClient(options: ApiClientOptions = {}): ApiClient {
  const baseUrl = (options.baseUrl ?? '').replace(/\/+$/, '');
  const doFetch =
    options.fetch ?? ((input: RequestInfo | URL, init?: RequestInit) => fetch(input, init));
  const csrfCookie = options.csrfCookie ?? CSRF_COOKIE;
  const readCsrf = options.csrfToken ?? (() => readCsrfCookie(csrfCookie));
  const newCorrelationId = options.correlationId ?? (() => crypto.randomUUID());

  async function primeCsrf(signal: AbortSignal | undefined): Promise<void> {
    if (options.csrfBootstrapPath) {
      await send(options.csrfBootstrapPath, signal ? { signal } : {});
    }
  }

  async function exchange<T>(path: string, init: RequestOptions = {}): Promise<ApiResponse<T>> {
    const method = init.method ?? 'GET';
    if (SAFE_METHODS.has(method)) {
      return send<T>(path, init);
    }
    if (!readCsrf() && options.csrfBootstrapPath) {
      await primeCsrf(init.signal);
    }
    try {
      return await send<T>(path, init);
    } catch (error) {
      // A token the server no longer accepts: fetch a fresh one and try once more.
      if (
        error instanceof ApiError &&
        error.status === 403 &&
        error.code === CSRF_INVALID_CODE &&
        options.csrfBootstrapPath
      ) {
        await primeCsrf(init.signal);
        return send<T>(path, init);
      }
      throw error;
    }
  }

  async function send<T>(path: string, init: RequestOptions = {}): Promise<ApiResponse<T>> {
    if (!path.startsWith('/') || path.startsWith('//')) {
      throw new TypeError(`API path must start with a single "/": ${path}`);
    }
    const method = init.method ?? 'GET';
    const correlationId = newCorrelationId();
    const headers = new Headers({
      Accept: 'application/json, application/problem+json',
      ...options.headers,
    });
    for (const [name, value] of Object.entries(init.headers ?? {})) {
      headers.set(name, value);
    }
    headers.set(CORRELATION_HEADER, correlationId);
    if (init.body !== undefined) {
      headers.set(
        'Content-Type',
        init.contentType ??
          (method === 'PATCH' ? 'application/merge-patch+json' : 'application/json'),
      );
    }
    if (init.ifMatch) {
      headers.set('If-Match', init.ifMatch);
    }
    if (init.idempotencyKey) {
      headers.set('Idempotency-Key', init.idempotencyKey);
    }
    if (!SAFE_METHODS.has(method)) {
      const token = readCsrf();
      if (token) {
        headers.set(CSRF_HEADER, token);
      }
    }

    const requestInit: RequestInit = {
      method,
      headers,
      credentials: 'same-origin',
      cache: 'no-store',
      redirect: 'error',
    };
    if (init.body !== undefined) {
      requestInit.body = JSON.stringify(init.body);
    }
    if (init.signal) {
      requestInit.signal = init.signal;
    }

    let response: Response;
    try {
      response = await doFetch(
        `${baseUrl}${API_PREFIX}${path}${queryString(init.query)}`,
        requestInit,
      );
    } catch (cause) {
      if (init.signal?.aborted || isAbortError(cause)) {
        throw new ApiError(
          'aborted',
          'The request was cancelled.',
          undefined,
          undefined,
          correlationId,
          { cause },
        );
      }
      throw new ApiError(
        'network',
        'The server could not be reached.',
        undefined,
        undefined,
        correlationId,
        {
          cause,
        },
      );
    }

    const responseCorrelationId = response.headers.get(CORRELATION_HEADER) ?? correlationId;
    if (!response.ok) {
      const error = await toApiError(response, responseCorrelationId);
      if (error.status === 401) {
        options.onUnauthorized?.(error);
      }
      throw error;
    }
    const etag = response.headers.get('ETag') ?? undefined;
    if (response.status === 204 || method === 'HEAD') {
      return {
        data: undefined as T,
        status: response.status,
        etag,
        correlationId: responseCorrelationId,
      };
    }
    try {
      // Accepted requests (202) and some others carry no body.
      const text = await response.text();
      return {
        data: (text.trim() === '' ? undefined : JSON.parse(text)) as T,
        status: response.status,
        etag,
        correlationId: responseCorrelationId,
      };
    } catch (cause) {
      throw new ApiError(
        'invalid-response',
        'The server sent a response that could not be read.',
        response.status,
        undefined,
        responseCorrelationId,
        { cause },
      );
    }
  }

  async function request<T>(path: string, init: RequestOptions = {}): Promise<T> {
    return (await exchange<T>(path, init)).data;
  }

  return {
    request,
    exchange,
    get: (path, init) => request(path, { ...init, method: 'GET' }),
    post: (path, body, init) => request(path, { ...init, method: 'POST', body }),
    put: (path, body, init) => request(path, { ...init, method: 'PUT', body }),
    patch: (path, body, init) => request(path, { ...init, method: 'PATCH', body }),
    delete: (path, init) => request(path, { ...init, method: 'DELETE' }),
  };
}

async function toApiError(response: Response, correlationId: string): Promise<ApiError> {
  const contentType = response.headers.get('Content-Type') ?? '';
  if (contentType.includes('json')) {
    try {
      const parsed = problemDetailsSchema.safeParse(await response.json());
      if (parsed.success) {
        const problem = parsed.data;
        return new ApiError(
          'problem',
          problem.detail ?? problem.title ?? problem.code,
          response.status,
          problem,
          problem.correlationId ?? correlationId,
        );
      }
    } catch {
      // Falls through to a generic HTTP error.
    }
  }
  return new ApiError(
    'http',
    `Request failed with status ${response.status}.`,
    response.status,
    undefined,
    correlationId,
  );
}

function queryString(query: RequestOptions['query']): string {
  if (!query) {
    return '';
  }
  const params = new URLSearchParams();
  for (const [name, value] of Object.entries(query)) {
    if (value !== undefined) {
      params.append(name, String(value));
    }
  }
  const text = params.toString();
  return text ? `?${text}` : '';
}

function isAbortError(error: unknown): boolean {
  return error instanceof Error && (error.name === 'AbortError' || error.name === 'TimeoutError');
}

/** Reads a CSRF cookie; undefined outside the browser (server-side requests carry no CSRF token). */
export function readCsrfCookie(cookieName: string = CSRF_COOKIE): string | undefined {
  if (typeof document === 'undefined') {
    return undefined;
  }
  for (const part of document.cookie.split(';')) {
    const [name, ...rest] = part.trim().split('=');
    if (name === cookieName) {
      return decodeURIComponent(rest.join('='));
    }
  }
  return undefined;
}
