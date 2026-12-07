import { expect, test, type Page } from '@playwright/test';

import { loadState, saveState } from './state';
import {
  adminPost,
  ADMIN_URL,
  csrfToken,
  literal,
  sql,
  staffSignIn,
  STOREFRONT_URL,
  uniqueEmail,
} from './support';

/** Security flows of the Task 14 brief Section 28. */
test.describe.configure({ mode: 'serial' });

const state = loadState();
const email = uniqueEmail('security');
const password = 'security checks for the storefront';

async function registerAndSignIn(page: Page) {
  await page.goto(`${STOREFRONT_URL}/en/register`);
  await page.getByLabel('Full name').fill('Rotha Pich');
  await page.getByLabel('Email address').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Create account' }).click();
  await expect(page.getByRole('heading', { name: 'Thank you' })).toBeVisible();
  await page.goto(`${STOREFRONT_URL}/en/sign-in?next=%2Faccount`);
  await page.getByLabel('Email address').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page).toHaveURL(`${STOREFRONT_URL}/en/account`);
}

test('dashboard pages and APIs refuse visitors without a staff session', async ({
  page,
  request,
}) => {
  await page.goto(`${ADMIN_URL}/admin/staff?status=ACTIVE`);
  await expect(page).toHaveURL(`${ADMIN_URL}/admin/sign-in?next=%2Fstaff%3Fstatus%3DACTIVE`);
  for (const path of [
    '/admin/staff',
    '/admin/audit-records',
    '/admin/settings',
    '/admin/approvals',
    '/admin/me',
  ]) {
    const response = await request.get(`${ADMIN_URL}/api/v1${path}`);
    expect(response.status(), path).toBe(401);
  }
});

test('a customer session is not a staff session, and a staff session is not a customer session', async ({
  page,
}) => {
  await registerAndSignIn(page);
  expect((await page.request.get(`${STOREFRONT_URL}/api/v1/store/account`)).status()).toBe(200);
  expect((await page.request.get(`${ADMIN_URL}/api/v1/admin/me`)).status()).toBe(401);
  expect((await page.request.get(`${STOREFRONT_URL}/api/v1/admin/me`)).status()).not.toBe(200);

  const staff = await page.context().browser()!.newPage();
  await staffSignIn(staff, state.admin);
  saveState(state);
  expect((await staff.request.get(`${ADMIN_URL}/api/v1/admin/me`)).status()).toBe(200);
  expect((await staff.request.get(`${STOREFRONT_URL}/api/v1/store/account`)).status()).toBe(401);
  await staff.close();
});

test('state-changing requests need the CSRF token and an allowed origin', async ({ page }) => {
  await registerSignInOnly(page);
  const noToken = await page.request.post(`${STOREFRONT_URL}/api/v1/store/account/password`, {
    data: { currentPassword: password, newPassword: 'x'.repeat(20) },
    headers: { Origin: STOREFRONT_URL },
  });
  expect(noToken.status()).toBe(403);
  expect(((await noToken.json()) as { code: string }).code).toBe('CSRF_TOKEN_INVALID');

  const token = await csrfToken(page.context(), 'XSRF-TOKEN');
  const foreign = await page.request.post(`${STOREFRONT_URL}/api/v1/store/account/password`, {
    data: { currentPassword: password, newPassword: 'x'.repeat(20) },
    headers: { Origin: 'https://attacker.example', 'X-XSRF-TOKEN': token },
  });
  expect(foreign.status()).toBe(403);
  expect(((await foreign.json()) as { code: string }).code).toBe('ORIGIN_NOT_ALLOWED');
});

test('signing out ends the session on the server, and an expired session sends the customer to sign in', async ({
  page,
}) => {
  await registerSignInOnly(page);
  const session = (await page.context().cookies()).find((c) => c.name.endsWith('sf_session'))!;
  await page.getByRole('button', { name: 'Sign out' }).first().click();
  await expect(page.getByRole('banner').getByRole('link', { name: 'Sign in' })).toBeVisible();

  // Replaying the old session cookie does not work.
  const replay = await page.context().browser()!.newContext();
  await replay.addCookies([session]);
  expect((await replay.request.get(`${STOREFRONT_URL}/api/v1/store/account`)).status()).toBe(401);
  await replay.close();

  // Idle expiry: the session's last use is moved back beyond the 60-minute limit.
  await registerSignInOnly(page);
  const id = sql(`select id from customer_account where email = ${literal(email)}`)[0]!;
  sql(
    `update spring_session set last_access_time = last_access_time - 7200000 where principal_name = 'customer:${id}'`,
  );
  await page.goto(`${STOREFRONT_URL}/en/account`);
  await expect(page).toHaveURL(/\/en\/sign-in\?next=%2Faccount/);
});

test('no credential, token, or secret is kept in browser storage; session cookies are HttpOnly', async ({
  page,
}) => {
  await registerSignInOnly(page);
  const staff = await page.context().browser()!.newPage();
  await staffSignIn(staff, state.owner);
  saveState(state);
  for (const p of [page, staff]) {
    // Reads browser storage to prove it is empty of secrets (the application itself never uses it).
    /* eslint-disable no-restricted-globals */
    const storage = await p.evaluate(() =>
      JSON.stringify([...Object.entries(localStorage), ...Object.entries(sessionStorage)]),
    );
    /* eslint-enable no-restricted-globals */
    expect(storage).not.toContain(password);
    expect(storage).not.toMatch(/token|secret|password|session/i);
  }
  const cookies = await staff.context().cookies();
  for (const cookie of cookies.filter((c) => /session/.test(c.name))) {
    expect(cookie.httpOnly, cookie.name).toBe(true);
    expect(cookie.sameSite, cookie.name).toBe('Lax');
  }
  await staff.close();
});

test('production builds send a nonce-based Content Security Policy without unsafe-eval', async ({
  page,
}) => {
  const violations: string[] = [];
  page.on('console', (message) => {
    if (/Content Security Policy|CSP/i.test(message.text())) violations.push(message.text());
  });
  for (const url of [`${STOREFRONT_URL}/en/sign-in`, `${ADMIN_URL}/admin/sign-in`]) {
    const response = await page.goto(url);
    const csp = response!.headers()['content-security-policy'] ?? '';
    expect(csp, url).toMatch(/script-src [^;]*'nonce-[A-Za-z0-9+/=]+'/);
    expect(csp, url).toContain("'strict-dynamic'");
    expect(csp, url).not.toContain("'unsafe-eval'");
    expect(csp, url).toContain("frame-ancestors 'none'");
    expect(csp, url).toContain("object-src 'none'");
    const scripts = await page
      .locator('script')
      .evaluateAll((nodes) => nodes.map((n) => (n as HTMLScriptElement).nonce));
    expect(scripts.length).toBeGreaterThan(0);
    expect(
      scripts.every((nonce) => nonce.length > 0),
      url,
    ).toBe(true);
    await expect(page.getByRole('button', { name: 'Sign in' })).toBeEnabled();
  }
  expect(violations).toEqual([]);
});

test('removing a role takes effect on the next request of a signed-in staff member', async ({
  page,
  browser,
}) => {
  const kosal = state.others?.['kosal'];
  expect(kosal, 'Kosal is created by the approval flows').toBeTruthy();
  const kosalPage = await browser.newPage();
  await staffSignIn(kosalPage, kosal!);
  saveState({ ...state, others: { ...state.others, kosal: kosal! } });
  expect((await kosalPage.request.get(`${ADMIN_URL}/api/v1/admin/staff`)).status()).toBe(200);

  await staffSignIn(page, state.admin);
  saveState(state);
  const kosalId = sql(`select id from staff_account where email = ${literal(kosal!.email)}`)[0]!;
  const administrator = sql("select id from role where code = 'ADMINISTRATOR'")[0]!;
  const removed = await adminPost(page, `/admin/staff/${kosalId}/role-change-requests`, {
    grant: [],
    remove: [administrator],
    reason: 'Duties changed',
  });
  // Removals apply at once (200); only grants wait for approval (202).
  expect(removed.status()).toBe(200);

  // The same, still signed-in session loses the permission at once.
  expect((await kosalPage.request.get(`${ADMIN_URL}/api/v1/admin/staff`)).status()).toBe(403);
  await kosalPage.goto(`${ADMIN_URL}/admin/staff`);
  await expect(kosalPage.getByTestId('access-denied')).toBeVisible();
  await expect(
    kosalPage.getByRole('complementary').getByRole('link', { name: 'Staff accounts' }),
  ).toHaveCount(0);
  await kosalPage.close();
});

async function registerSignInOnly(page: Page) {
  const exists =
    sql(`select count(*) from customer_account where email = ${literal(email)}`)[0] === '1';
  if (!exists) {
    await registerAndSignIn(page);
    return;
  }
  await page.goto(`${STOREFRONT_URL}/en/sign-in?next=%2Faccount`);
  await page.getByLabel('Email address').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page).toHaveURL(`${STOREFRONT_URL}/en/account`);
}
