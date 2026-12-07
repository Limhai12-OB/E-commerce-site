/**
 * Content Security Policy and security headers of both Next.js applications (Task 14 finding F-01;
 * docs/04-system-architecture/SECURITY_ARCHITECTURE.md Section 8).
 *
 * Strategy: a fresh nonce per request, set by each application's proxy. Next.js reads the nonce from the request's
 * Content-Security-Policy header and puts it on the scripts it renders; `'strict-dynamic'` lets those scripts load the
 * application's chunks. No inline script runs without the nonce and `'unsafe-inline'` is never allowed for scripts.
 *
 * Consequences and remaining limitations, recorded in SECURITY_ARCHITECTURE.md:
 * - Every page is rendered per request (a nonce cannot be baked into static HTML).
 * - `style-src-attr 'unsafe-inline'` allows inline `style="..."` attributes, which React writes for some components;
 *   style elements still need the nonce.
 * - Development (`next dev`) additionally allows `'unsafe-eval'` (React's debugging) and inline styles injected by
 *   the development server, and WebSocket connections for hot reload. These exceptions are only added when
 *   `development` is true, which the proxies set from NODE_ENV.
 */
export interface CspOptions {
  nonce: string;
  development: boolean;
  /** Adds `upgrade-insecure-requests`; set when the site is served over HTTPS. */
  https: boolean;
}

export function contentSecurityPolicy({ nonce, development, https }: CspOptions): string {
  const directives: Record<string, string[]> = {
    'default-src': ["'self'"],
    'script-src': [
      "'self'",
      `'nonce-${nonce}'`,
      "'strict-dynamic'",
      ...(development ? ["'unsafe-eval'"] : []),
    ],
    // In development the dev server injects style elements without a nonce; a nonce would disable 'unsafe-inline'.
    'style-src': development ? ["'self'", "'unsafe-inline'"] : ["'self'", `'nonce-${nonce}'`],
    'style-src-attr': ["'unsafe-inline'"],
    'img-src': ["'self'", 'data:', 'blob:'],
    'font-src': ["'self'"],
    'connect-src': ["'self'", ...(development ? ['ws:', 'wss:'] : [])],
    'media-src': ["'self'"],
    'worker-src': ["'self'", 'blob:'],
    'manifest-src': ["'self'"],
    'frame-src': ["'none'"],
    'frame-ancestors': ["'none'"],
    'form-action': ["'self'"],
    'base-uri': ["'self'"],
    'object-src': ["'none'"],
  };
  const policy = Object.entries(directives).map(([name, values]) => `${name} ${values.join(' ')}`);
  if (https) {
    policy.push('upgrade-insecure-requests');
  }
  return policy.join('; ');
}

/** A 128-bit random nonce, base64 encoded (Web Crypto: available in the Next.js proxy runtime). */
export function newNonce(): string {
  const bytes = new Uint8Array(16);
  crypto.getRandomValues(bytes);
  let binary = '';
  for (const byte of bytes) {
    binary += String.fromCharCode(byte);
  }
  return btoa(binary);
}

/**
 * Page headers added by the proxies besides the CSP. `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`,
 * and `Permissions-Policy` are set for every path, static files included, in each next.config.ts. HSTS only over
 * HTTPS (in production the load balancer terminates TLS and may set it as well).
 */
export function pageSecurityHeaders(https: boolean): Record<string, string> {
  return {
    'Cross-Origin-Opener-Policy': 'same-origin',
    ...(https ? { 'Strict-Transport-Security': 'max-age=31536000; includeSubDomains' } : {}),
  };
}

/** Whether the site is served over HTTPS: the public origin given at deployment, else the request itself. */
export function servedOverHttps(requestUrl: string, publicOrigin: string | undefined): boolean {
  return (publicOrigin ?? requestUrl).startsWith('https:');
}

/**
 * Makes the given request headers visible to the page render, on top of whatever the response already overrides
 * (Next.js passes request header changes from the proxy through these response headers; NextResponse.next with
 * `request.headers` does the same). Needed when another middleware, such as next-intl's, created the response.
 */
export function forwardRequestHeaders(
  response: { headers: Headers },
  original: Headers,
  added: Record<string, string>,
): void {
  const OVERRIDE = 'x-middleware-override-headers';
  const existing = response.headers.get(OVERRIDE);
  const names = new Set(
    existing
      ? existing
          .split(',')
          .map((name) => name.trim())
          .filter(Boolean)
      : [...original.keys()],
  );
  if (!existing) {
    for (const [name, value] of original) {
      response.headers.set(`x-middleware-request-${name}`, value);
    }
  }
  for (const [name, value] of Object.entries(added)) {
    const lower = name.toLowerCase();
    names.add(lower);
    response.headers.set(`x-middleware-request-${lower}`, value);
  }
  response.headers.set(OVERRIDE, [...names].join(','));
}
