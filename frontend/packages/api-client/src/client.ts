import { problemDetailsSchema } from '@commerce/validation';

import { ApiError } from './errors';

/** Request header carrying the correlation id (backend CorrelationIdFilter). */
export const CORRELATION_HEADER = 'X-Request-Id';
/** Cookie and header of the backend's CSRF protection (Spring Security CookieCsrfTokenRepository). */
export const CSRF_COOKIE = 'XSRF-TOKEN';
export const CSRF_HEADER = 'X-XSRF-TOKEN';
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
  /** Reads the CSRF token for unsafe methods; defaults to the XSRF-TOKEN cookie in the browser. */
  csrfToken?: () => string | undefined;
  /** Creates a correlation id per request; defaults to crypto.randomUUID(). */
  correlationId?: () => string;
  /** Extra headers for every request, for example `Accept-Language`. */
  headers?: Record<string, string>;
}

export interface RequestOptions {
  method?: HttpMethod;
  /** Serialized as JSON. */
  body?: unknown;
  query?: Record<string, string | number | boolean | undefined>;
  headers?: Record<string, string>;
  signal?: AbortSignal;
}

export interface ApiClient {
  /** Sends a request to `/api/v1{path}` and returns the parsed JSON body (undefined for 204). */
  request<T>(path: string, options?: RequestOptions): Promise<T>;
  get<T>(path: string, options?: Omit<RequestOptions, 'method' | 'body'>): Promise<T>;
  post<T>(
    path: string,
    body?: unknown,
    options?: Omit<RequestOptions, 'method' | 'body'>,
  ): Promise<T>;
}

export function createApiClient(options: ApiClientOptions = {}): ApiClient {
  const baseUrl = (options.baseUrl ?? '').replace(/\/+$/, '');
  const doFetch =
    options.fetch ?? ((input: RequestInfo | URL, init?: RequestInit) => fetch(input, init));
  const readCsrf = options.csrfToken ?? readCsrfCookie;
  const newCorrelationId = options.correlationId ?? (() => crypto.randomUUID());

  async function request<T>(path: string, init: RequestOptions = {}): Promise<T> {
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
      headers.set('Content-Type', 'application/json');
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
      throw await toApiError(response, responseCorrelationId);
    }
    if (response.status === 204 || method === 'HEAD') {
      return undefined as T;
    }
    try {
      return (await response.json()) as T;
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

  return {
    request,
    get: (path, init) => request(path, { ...init, method: 'GET' }),
    post: (path, body, init) => request(path, { ...init, method: 'POST', body }),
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

/** Reads the XSRF-TOKEN cookie; undefined outside the browser (server-side requests carry no CSRF token). */
export function readCsrfCookie(): string | undefined {
  if (typeof document === 'undefined') {
    return undefined;
  }
  for (const part of document.cookie.split(';')) {
    const [name, ...rest] = part.trim().split('=');
    if (name === CSRF_COOKIE) {
      return decodeURIComponent(rest.join('='));
    }
  }
  return undefined;
}
