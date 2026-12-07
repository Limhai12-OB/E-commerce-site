import { expect, test } from '@playwright/test';

import { ADMIN_URL } from '../playwright.config';

import { expectNoAccessibilityViolations } from './a11y';

test.describe('administration dashboard', () => {
  test('serves the shell under /admin, marked as development, without a login', async ({
    page,
  }) => {
    await page.goto(`${ADMIN_URL}/`);
    await expect(page).toHaveURL(`${ADMIN_URL}/admin`);
    await expect(page.locator('html')).toHaveAttribute('lang', 'en');
    await expect(page.getByRole('banner')).toContainText('Development');
    await expect(page.getByRole('heading', { level: 1 })).toHaveText('Dashboard overview');
    await expect(page.getByText(/Staff sign-in is not available yet/)).toBeVisible();
    await expect(page.getByLabel(/password/i)).toHaveCount(0);
    await expect(page).toHaveTitle('Administration (development)');
    await expectNoAccessibilityViolations(page);
  });

  test('shows the sidebar on desktop and behind the menu button on mobile', async ({
    page,
    isMobile,
  }) => {
    await page.goto(`${ADMIN_URL}/admin`);
    const nav = page.getByRole('navigation', { name: 'Dashboard' });
    if (isMobile) {
      await expect(nav).toBeHidden();
      await page.getByRole('button', { name: 'Navigation menu' }).click();
    }
    await expect(nav).toBeVisible();
    await expect(nav.getByRole('link', { name: 'Overview' })).toHaveAttribute(
      'aria-current',
      'page',
    );
    await expect(nav.getByText('Not available yet')).toHaveCount(8);
  });

  test('returns 404 for pages that do not exist yet', async ({ page }) => {
    const response = await page.goto(`${ADMIN_URL}/admin/orders`);
    expect(response?.status()).toBe(404);
    await expect(page.getByRole('heading', { level: 1 })).toHaveText('Page not found');
  });
});
