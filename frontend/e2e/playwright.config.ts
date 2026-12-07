import { defineConfig, devices } from '@playwright/test';

const STOREFRONT_URL = process.env.STOREFRONT_URL ?? 'http://localhost:3000';
const ADMIN_URL = process.env.ADMIN_URL ?? 'http://localhost:3001';

/**
 * Runs against production builds (`pnpm build` first). Starts both applications unless they are already running.
 * Tests that need the backend skip themselves when it is not reachable (tests/backend.spec.ts).
 */
export default defineConfig({
  testDir: './tests',
  fullyParallel: true,
  forbidOnly: Boolean(process.env.CI),
  retries: process.env.CI ? 1 : 0,
  reporter: process.env.CI ? [['list'], ['html', { open: 'never' }]] : 'list',
  use: {
    trace: 'retain-on-failure',
    locale: 'en-US',
  },
  projects: [
    { name: 'desktop-chromium', use: { ...devices['Desktop Chrome'] } },
    { name: 'mobile-chromium', use: { ...devices['Pixel 7'] } },
  ],
  webServer: [
    {
      command: 'pnpm --filter @commerce/storefront start',
      url: `${STOREFRONT_URL}/km`,
      reuseExistingServer: !process.env.CI,
      timeout: 60_000,
      env: { NEXT_TELEMETRY_DISABLED: '1' },
    },
    {
      command: 'pnpm --filter @commerce/admin start',
      url: `${ADMIN_URL}/admin`,
      reuseExistingServer: !process.env.CI,
      timeout: 60_000,
      env: { NEXT_TELEMETRY_DISABLED: '1' },
    },
  ],
});

export { ADMIN_URL, STOREFRONT_URL };
