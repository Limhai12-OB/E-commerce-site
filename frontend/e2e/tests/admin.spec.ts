import { expect, test } from '@playwright/test';

import { ADMIN_URL } from '../playwright.config';

import { expectNoAccessibilityViolations } from './a11y';

test.describe('administration dashboard without a session', () => {
  test('sends visitors to staff sign-in, which is accessible and has no development placeholder', async ({
    page,
  }) => {
    await page.goto(`${ADMIN_URL}/`);
    await expect(page).toHaveURL(`${ADMIN_URL}/admin/sign-in`);
    await expect(page.locator('html')).toHaveAttribute('lang', 'en');
    await expect(page.getByRole('heading', { level: 1 })).toHaveText('Staff sign-in');
    await expect(page.getByLabel('Email address')).toHaveAttribute('autocomplete', 'username');
    await expect(page.getByLabel('Password', { exact: true })).toHaveAttribute(
      'autocomplete',
      'current-password',
    );
    await expect(page).toHaveTitle('Staff sign-in · Administration');
    await expect(page.getByText(/not available yet and no business data/)).toHaveCount(0);
    await expectNoAccessibilityViolations(page);
  });

  test('keeps the requested page for after sign-in', async ({ page }) => {
    await page.goto(`${ADMIN_URL}/admin/audit?outcome=DENIED`);
    await expect(page).toHaveURL(`${ADMIN_URL}/admin/sign-in?next=%2Faudit%3Foutcome%3DDENIED`);
  });

  test('shows a generic message for wrong credentials', async ({ page }) => {
    await page.goto(`${ADMIN_URL}/admin/sign-in`);
    await page.getByLabel('Email address').fill('nobody@example.test');
    await page.getByLabel('Password', { exact: true }).fill('not the right password at all');
    await page.getByRole('button', { name: 'Sign in' }).click();
    await expect(page.getByRole('main').getByRole('alert')).toContainText(
      'The email address or password is not correct.',
    );
  });

  test('returns 404 for pages that do not exist', async ({ page }) => {
    const response = await page.goto(`${ADMIN_URL}/admin/orders`);
    expect(response?.status()).toBe(404);
    await expect(page.getByRole('heading', { level: 1 })).toHaveText('Page not found');
  });
});
