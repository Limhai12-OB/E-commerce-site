import { defineConfig, devices } from '@playwright/test';

const STOREFRONT_PORT = process.env.STOREFRONT_PORT ?? '3000';
const ADMIN_PORT = process.env.ADMIN_PORT ?? '3001';
const STOREFRONT_URL = process.env.STOREFRONT_URL ?? `http://localhost:${STOREFRONT_PORT}`;
const ADMIN_URL = process.env.ADMIN_URL ?? `http://localhost:${ADMIN_PORT}`;
const BACKEND_URL = process.env.BACKEND_INTERNAL_URL ?? 'http://localhost:8080';
const FULL_STACK = process.env.E2E_FULL_STACK === '1';

/**
 * Runs against production builds. `scripts/e2e-stack.sh` (or `scripts/dev.sh e2e`) prepares the complete stack: a
 * fresh database, the backend, Mailpit, and builds pointing at that backend. The global setup fails the run when the
 * backend is not reachable: no test skips because a service is missing (Task 14 finding F-03).
 *
 * The full-stack tests share accounts and run in one worker, in file order; the smoke tests also run on a mobile
 * viewport.
 */
export default defineConfig({
  testDir: './tests',
  globalSetup: './global-setup.ts',
  fullyParallel: !FULL_STACK,
  ...(FULL_STACK ? { workers: 1 } : {}),
  forbidOnly: Boolean(process.env.CI),
  retries: 0,
  reporter: process.env.CI ? [['list'], ['html', { open: 'never' }]] : 'list',
  timeout: 60_000,
  use: {
    trace: 'retain-on-failure',
    locale: 'en-US',
  },
  projects: [
    { name: 'desktop-chromium', use: { ...devices['Desktop Chrome'] } },
    {
      name: 'mobile-chromium',
      use: { ...devices['Pixel 7'] },
      testIgnore: /full-stack\//,
    },
  ],
  webServer: [
    {
      command: 'pnpm --filter @commerce/storefront start',
      url: `${STOREFRONT_URL}/km`,
      reuseExistingServer: !process.env.CI && !FULL_STACK,
      timeout: 60_000,
      env: { NEXT_TELEMETRY_DISABLED: '1', STOREFRONT_PORT, BACKEND_INTERNAL_URL: BACKEND_URL },
    },
    {
      command: 'pnpm --filter @commerce/admin start',
      url: `${ADMIN_URL}/admin/sign-in`,
      reuseExistingServer: !process.env.CI && !FULL_STACK,
      timeout: 60_000,
      env: { NEXT_TELEMETRY_DISABLED: '1', ADMIN_PORT, BACKEND_INTERNAL_URL: BACKEND_URL },
    },
  ],
});

export { ADMIN_URL, BACKEND_URL, FULL_STACK, STOREFRONT_URL };
