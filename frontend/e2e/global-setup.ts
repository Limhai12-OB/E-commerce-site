/**
 * Fails the run, instead of letting tests skip, when the backend (and for full-stack runs, Mailpit and the bootstrap
 * accounts) are missing.
 */
export default async function globalSetup(): Promise<void> {
  const backend = process.env.BACKEND_INTERNAL_URL ?? 'http://localhost:8080';
  const ready = await fetch(`${backend}/actuator/health/readiness`, {
    signal: AbortSignal.timeout(5000),
  })
    .then((r) => r.ok)
    .catch(() => false);
  if (!ready) {
    throw new Error(
      `The backend is not ready at ${backend}. Run the end-to-end tests with scripts/dev.sh e2e, which starts everything they need.`,
    );
  }
  if (process.env.E2E_FULL_STACK === '1') {
    const mailpit = process.env.MAILPIT_URL ?? 'http://localhost:8025';
    const mail = await fetch(`${mailpit}/api/v1/info`, { signal: AbortSignal.timeout(5000) })
      .then((r) => r.ok)
      .catch(() => false);
    if (!mail) {
      throw new Error(`Mailpit is not reachable at ${mailpit}.`);
    }
    for (const name of [
      'E2E_OWNER_EMAIL',
      'E2E_OWNER_PASSWORD',
      'E2E_ADMIN_EMAIL',
      'E2E_ADMIN_PASSWORD',
      'E2E_DB',
    ]) {
      if (!process.env[name]) {
        throw new Error(`${name} is not set. Run the full-stack tests with scripts/e2e-stack.sh.`);
      }
    }
  }
}
