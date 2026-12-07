import { expect, test } from '@playwright/test';

import { STOREFRONT_URL } from '../playwright.config';

import { expectNoAccessibilityViolations, expectNoHorizontalOverflow } from './a11y';

test.describe('storefront', () => {
  test('opens in Khmer on a first visit, even for an English browser', async ({ page }) => {
    await page.goto(`${STOREFRONT_URL}/`);
    await expect(page).toHaveURL(`${STOREFRONT_URL}/km`);
    await expect(page.locator('html')).toHaveAttribute('lang', 'km');
    await expect(page.getByRole('banner')).toContainText('ឈ្មោះហាងនឹងបញ្ជាក់ពេលក្រោយ');
    await expect(page.getByRole('heading', { level: 1 })).toHaveText('មូលដ្ឋានគ្រឹះនៃហាង');
    await expect(page.getByRole('contentinfo')).toBeVisible();
    await expect(page).toHaveTitle('ហាង (កំណែអភិវឌ្ឍន៍)');
    await expectNoAccessibilityViolations(page);
    await expectNoHorizontalOverflow(page);
  });

  test('switches to English on the same page and remembers the choice', async ({ page }) => {
    await page.goto(`${STOREFRONT_URL}/km`);
    const header = page.getByRole('banner');
    await header
      .getByRole('navigation', { name: 'ភាសា' })
      .getByRole('link', { name: 'English' })
      .click();
    await expect(page).toHaveURL(`${STOREFRONT_URL}/en`);
    await expect(page.locator('html')).toHaveAttribute('lang', 'en');
    await expect(page.getByRole('heading', { level: 1 })).toHaveText('Storefront foundation');
    await expect(header.getByRole('link', { name: /English/ })).toHaveAttribute(
      'aria-current',
      'true',
    );
    // Metadata is streamed: wait for the localized title before checking the page.
    await expect(page).toHaveTitle('Store (development)');
    await expectNoAccessibilityViolations(page);

    await page.goto(`${STOREFRONT_URL}/`);
    await expect(page).toHaveURL(`${STOREFRONT_URL}/en`);

    await page.getByRole('banner').getByRole('link', { name: 'ខ្មែរ' }).click();
    await expect(page.locator('html')).toHaveAttribute('lang', 'km');
    await page.goto(`${STOREFRONT_URL}/`);
    await expect(page).toHaveURL(`${STOREFRONT_URL}/km`);
  });

  test('renders Khmer text with the self-hosted Noto Sans Khmer font', async ({ page }) => {
    await page.goto(`${STOREFRONT_URL}/km`);
    const sample = page.locator('p[lang="km"]').first();
    await expect(sample).toBeVisible();
    await page.evaluate(() => document.fonts.ready);
    const loaded = await page.evaluate(() => document.fonts.check('16px "Noto Sans Khmer"', 'ក'));
    expect(loaded).toBe(true);
    expect(await sample.evaluate((el) => getComputedStyle(el).fontFamily)).toMatch(
      /^"?Noto Sans Khmer/,
    );
  });

  test('shows a localized not-found page with status 404', async ({ page }) => {
    const response = await page.goto(`${STOREFRONT_URL}/en/no-such-page`);
    expect(response?.status()).toBe(404);
    await expect(page.getByRole('heading', { level: 1 })).toHaveText('Page not found');
  });

  test('moves focus to the main content with the skip link', async ({ page, isMobile }) => {
    test.skip(isMobile, 'Keyboard navigation is checked on desktop');
    await page.goto(`${STOREFRONT_URL}/en`);
    await page.keyboard.press('Tab');
    const skip = page.getByRole('link', { name: 'Skip to main content' });
    await expect(skip).toBeFocused();
    await page.keyboard.press('Enter');
    await expect(page.locator('#main')).toBeFocused();
  });
});
