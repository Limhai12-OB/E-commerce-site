import { expect, test } from '@playwright/test';

import { ADMIN_URL, STOREFRONT_URL } from '../playwright.config';

const BACKEND_URL = process.env.BACKEND_INTERNAL_URL ?? 'http://localhost:8080';

/** Runs only when the backend is reachable (scripts/dev.sh db-up and scripts/dev.sh backend). */
test.describe('backend connection', () => {
  test.beforeAll(async ({ request }) => {
    const reachable = await request
      .get(`${BACKEND_URL}/actuator/health/readiness`, { timeout: 2000 })
      .then((r) => r.ok())
      .catch(() => false);
    test.skip(!reachable, `Backend not reachable at ${BACKEND_URL}`);
  });

  test('storefront reports the backend as ready', async ({ page }) => {
    await page.goto(`${STOREFRONT_URL}/en`);
    await expect(page.getByTestId('backend-status')).toHaveAttribute('data-state', 'ready');
  });

  test('dashboard reports the backend as ready', async ({ page }) => {
    await page.goto(`${ADMIN_URL}/admin`);
    await expect(page.getByTestId('backend-status')).toHaveAttribute('data-state', 'ready');
  });

  test('storefront forwards /api/v1/store to the backend, which denies by default', async ({
    request,
  }) => {
    const response = await request.get(`${STOREFRONT_URL}/api/v1/store/orders`, {
      headers: { 'X-Request-Id': 'e2e-storefront-0001' },
    });
    expect(response.status()).toBe(401);
    expect(response.headers()['content-type']).toContain('application/problem+json');
    const problem = await response.json();
    expect(problem).toMatchObject({
      status: 401,
      code: 'UNAUTHENTICATED',
      correlationId: 'e2e-storefront-0001',
    });
  });

  test('dashboard forwards /api/v1/admin to the backend, which denies by default', async ({
    request,
  }) => {
    const response = await request.get(`${ADMIN_URL}/api/v1/admin/staff`);
    expect(response.status()).toBe(401);
    expect((await response.json()).code).toBe('UNAUTHENTICATED');
  });

  test('a state-changing request without a CSRF token is rejected', async ({ request }) => {
    const response = await request.post(`${STOREFRONT_URL}/api/v1/store/cart`, { data: {} });
    expect(response.status()).toBe(403);
    expect((await response.json()).code).toBe('FORBIDDEN');
  });
});
