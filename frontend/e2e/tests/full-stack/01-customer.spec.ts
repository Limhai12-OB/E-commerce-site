import { expect, test, type Page } from '@playwright/test';

import { expectNoAccessibilityViolations } from '../a11y';

import { latestMessageTo, literal, sql, STOREFRONT_URL, uniqueEmail } from './support';

/** Customer flows of the Task 14 brief Section 28, against the real backend and database. */
test.describe.configure({ mode: 'serial' });

const email = uniqueEmail('customer');
const firstPassword = 'my first storefront sentence 42';
const secondPassword = 'a second sentence for this shop';
const thirdPassword = 'recovered through the email link';

test('registers, signs in, and sees the account', async ({ page }) => {
  await page.goto(`${STOREFRONT_URL}/en/register`);
  await page.getByLabel('Full name').fill('Sreymom Keo');
  await page.getByLabel('Email address').fill(email);
  await page.getByLabel(/^Phone number/).fill('012 345 678');
  await page.getByLabel('Password', { exact: true }).fill(firstPassword);
  await page.getByRole('button', { name: 'Create account' }).click();
  await expect(page.getByRole('heading', { name: 'Thank you' })).toBeVisible();
  expect(sql(`select count(*) from customer_account where email = ${literal(email)}`)).toEqual([
    '1',
  ]);

  await page.goto(`${STOREFRONT_URL}/en/account`);
  await expect(page).toHaveURL(/\/en\/sign-in\?next=%2Faccount/);
  await page.getByLabel('Email address').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(firstPassword);
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page).toHaveURL(`${STOREFRONT_URL}/en/account`);
  await expect(page.getByRole('heading', { name: 'My account' })).toBeVisible();
  await expect(page.getByText('Sreymom Keo')).toBeVisible();
  await expect(page.getByText('+85512345678')).toBeVisible();
  await expectNoAccessibilityViolations(page);
});

test('updates permitted details and changes the password', async ({ page }) => {
  await signIn(page, firstPassword);
  await page.getByRole('button', { name: 'Edit details' }).click();
  await page.getByLabel('Full name').fill('Sreymom Keo Chan');
  await page.getByRole('button', { name: 'Save details' }).click();
  await expect(page.getByText('Your details were saved.')).toBeVisible();
  await expect(page.getByText('Sreymom Keo Chan')).toBeVisible();
  expect(sql(`select full_name from customer_account where email = ${literal(email)}`)).toEqual([
    'Sreymom Keo Chan',
  ]);

  await page.getByLabel('Current password').fill(firstPassword);
  await page.getByLabel('New password', { exact: true }).fill(secondPassword);
  await page.getByRole('button', { name: 'Change password' }).click();
  await expect(page.getByText(/Your password was changed/)).toBeVisible();
});

test('signs out, recovers the password through the local mail channel, and signs in with the new one', async ({
  page,
  request,
}) => {
  await signIn(page, secondPassword);
  await page.getByRole('button', { name: 'Sign out' }).first().click();
  await expect(page).toHaveURL(/\/en(\/sign-in.*)?$/);
  await page.goto(`${STOREFRONT_URL}/en/account`);
  await expect(page).toHaveURL(/\/en\/sign-in/);

  await page.goto(`${STOREFRONT_URL}/en/account-recovery`);
  await page.getByLabel('Email address').fill(email);
  await page.getByRole('button', { name: 'Send link' }).click();
  await expect(page.getByRole('heading', { name: 'Check your email' })).toBeVisible();

  const message = await latestMessageTo(request, email, /Reset your password/);
  const link = /https?:\/\/\S+\/account-recovery#token=[A-Za-z0-9_-]+/.exec(message.text)?.[0];
  expect(link, 'recovery link in the message').toBeTruthy();
  await page.goto(link!);
  await expect(page).not.toHaveURL(/token=/);
  await page.getByLabel('New password', { exact: true }).fill(thirdPassword);
  await page.getByLabel('Repeat the new password').fill(thirdPassword);
  await page.getByRole('button', { name: 'Save new password' }).click();
  await expect(page.getByRole('heading', { name: 'Password changed' })).toBeVisible();

  // The used link does not work a second time (the server says so when it is submitted).
  await page.goto(link!);
  await page.getByLabel('New password', { exact: true }).fill('another sentence never accepted');
  await page.getByLabel('Repeat the new password').fill('another sentence never accepted');
  await page.getByRole('button', { name: 'Save new password' }).click();
  await expect(page.getByText(/This link is not valid any more/)).toBeVisible();

  await page.goto(`${STOREFRONT_URL}/en/sign-in`);
  await page.getByLabel('Email address').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(secondPassword);
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page.getByRole('main').getByRole('alert')).toContainText('not correct');
  await signIn(page, thirdPassword);
});

test('switches between Khmer and English, keeping the page and its parameters', async ({
  page,
  browser,
}) => {
  await signIn(page, thirdPassword);
  await page.getByRole('banner').getByRole('link', { name: 'ខ្មែរ' }).click();
  await expect(page).toHaveURL(`${STOREFRONT_URL}/km/account`);
  await expect(page.locator('html')).toHaveAttribute('lang', 'km');

  // Without a session (signed-in customers are sent on from the sign-in page): query and anchor are kept.
  const visitor = await browser.newPage();
  await visitor.goto(`${STOREFRONT_URL}/km/sign-in?next=%2Faccount#main`);
  await visitor.getByRole('banner').getByRole('link', { name: 'English' }).click();
  await expect(visitor).toHaveURL(`${STOREFRONT_URL}/en/sign-in?next=%2Faccount#main`);
  await visitor.close();
});

async function signIn(page: Page, password: string) {
  await page.goto(`${STOREFRONT_URL}/en/sign-in?next=%2Faccount`);
  await page.getByLabel('Email address').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page).toHaveURL(`${STOREFRONT_URL}/en/account`);
}
