import 'server-only';

/** Backend origin for server-side requests (never exposed to the browser). */
export function backendInternalUrl(): string {
  return (process.env.BACKEND_INTERNAL_URL ?? 'http://localhost:8080').replace(/\/+$/, '');
}

export type BackendReadiness = 'ready' | 'unavailable';

/** Reads the backend readiness probe; any failure or timeout counts as unavailable. */
export async function readBackendReadiness(timeoutMs = 2000): Promise<BackendReadiness> {
  try {
    const response = await fetch(`${backendInternalUrl()}/actuator/health/readiness`, {
      cache: 'no-store',
      signal: AbortSignal.timeout(timeoutMs),
      headers: { Accept: 'application/json' },
    });
    if (!response.ok) {
      return 'unavailable';
    }
    const body = (await response.json()) as { status?: unknown };
    return body.status === 'UP' ? 'ready' : 'unavailable';
  } catch {
    return 'unavailable';
  }
}
