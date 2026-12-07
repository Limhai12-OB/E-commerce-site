import { expect, test, type Page } from '@playwright/test';

import { expectNoAccessibilityViolations } from '../a11y';

import { loadState, saveState } from './state';
import {
  ADMIN_URL,
  completeSetup,
  decideFirst,
  enrol,
  literal,
  openStaff,
  sql,
  staffSignIn,
  staffSignOut,
  uniqueEmail,
  type StaffCredentials,
} from './support';

/** Staff flows of the Task 14 brief Section 28: bootstrap accounts, second factor, staff administration. */
test.describe.configure({ mode: 'serial' });

const state = loadState();
const vanna: StaffCredentials = {
  email: uniqueEmail('vanna'),
  password: 'a staff sentence she chose herself',
};

async function sidebarLinks(page: Page): Promise<string[]> {
  const nav = page.getByRole('complementary').getByRole('navigation', { name: 'Dashboard' });
  return nav.getByRole('link').allTextContents();
}

test('the bootstrapped owner enrols the second factor at first sign-in and sees owner pages only', async ({
  page,
}) => {
  await page.goto(`${ADMIN_URL}/admin`);
  await expect(page).toHaveURL(`${ADMIN_URL}/admin/sign-in`);
  await page.getByLabel('Email address').fill(state.owner.email);
  await page.getByLabel('Password', { exact: true }).fill(state.owner.password);
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page).toHaveURL(`${ADMIN_URL}/admin/second-factor-enrollment`);
  await expect(page.getByText(/you must set up two-step verification/)).toBeVisible();
  await expectNoAccessibilityViolations(page);
  await enrol(page, state.owner);
  await expect(page).toHaveURL(`${ADMIN_URL}/admin`);
  await expect(page.getByRole('heading', { name: 'Dashboard overview' })).toBeVisible();
  expect(await sidebarLinks(page)).toEqual([
    'Overview',
    'Approvals',
    'Audit log',
    'Roles and permissions',
  ]);
  await expectNoAccessibilityViolations(page);
  saveState(state);

  // A second sign-in asks for a code from the authenticator app.
  await staffSignOut(page);
  await staffSignIn(page, state.owner);
});

test('the administrator enrols and sees the administration pages', async ({ page }) => {
  await staffSignIn(page, state.admin);
  expect(state.admin.secret).toBeTruthy();
  saveState(state);
  expect(await sidebarLinks(page)).toEqual([
    'Overview',
    'Approvals',
    'Staff accounts',
    'Roles and permissions',
    'Business settings',
  ]);
  await page.goto(`${ADMIN_URL}/admin/audit`);
  await expect(page.getByTestId('access-denied')).toBeVisible();
});

test('the administrator creates a staff account; the person sets a password through the setup link', async ({
  page,
  browser,
}) => {
  await staffSignIn(page, state.admin);
  await page.getByRole('link', { name: 'Staff accounts' }).first().click();
  await page.getByRole('link', { name: 'Add staff account' }).click();
  await page.getByLabel('Full name').fill('Vanna Sok');
  await page.getByLabel('Email address').fill(vanna.email);
  await page.getByRole('button', { name: 'Create account' }).click();
  await expect(page.getByRole('heading', { name: 'Staff account created' })).toBeVisible();
  const link = (await page.getByTestId('setup-link').textContent())!.trim();
  expect(link).toMatch(/\/admin\/credential-setup#token=/);

  await completeSetup(browser, link, vanna.password);
  const fresh = await browser.newPage();
  await staffSignIn(fresh, vanna);
  expect(await sidebarLinks(fresh)).toEqual(['Overview']);
  await fresh.goto(`${ADMIN_URL}/admin/staff`);
  await expect(fresh.getByTestId('access-denied')).toBeVisible();
  await fresh.close();
});

test('a granted role takes effect only after approval and execution, and changes the navigation', async ({
  page,
  browser,
}) => {
  await staffSignIn(page, state.admin);
  await openStaff(page, 'Vanna Sok');
  await page.getByRole('button', { name: 'Change roles' }).click();
  const dialog = page.getByRole('dialog', { name: 'Change roles' });
  await dialog.getByRole('checkbox', { name: /^Administrator/ }).check();
  await dialog.getByLabel('Reason').fill('Vanna joins the administration team');
  await dialog.getByRole('button', { name: 'Submit changes' }).click();
  await expect(page.getByText(/1 role request is waiting for approval/)).toBeVisible();
  expect(
    sql(
      `select count(*) from staff_role_assignment sr join staff_account s on s.id = sr.staff_id where s.email = ${literal(vanna.email)}`,
    ),
  ).toEqual(['0']);

  const owner = await browser.newPage();
  await staffSignIn(owner, state.owner);
  saveState(state);
  await decideFirst(owner, 'AWAITING_MY_DECISION', 'Approve');

  await page.goto(`${ADMIN_URL}/admin/approvals?queue=AWAITING_EXECUTION`);
  await page.getByRole('link', { name: 'Grant access' }).first().click();
  await page.getByRole('button', { name: 'Carry out' }).click();
  await page.getByRole('dialog').getByRole('button', { name: 'Carry out' }).click();
  await expect(page.getByText('The change was carried out.')).toBeVisible();
  expect(
    sql(
      `select r.code from staff_role_assignment sr join role r on r.id = sr.role_id join staff_account s on s.id = sr.staff_id where s.email = ${literal(vanna.email)}`,
    ),
  ).toEqual(['ADMINISTRATOR']);
  await owner.close();

  // Vanna now holds sensitive permissions: the second factor is required at the next sign-in.
  const vannaPage = await browser.newPage();
  await staffSignIn(vannaPage, vanna);
  expect(vanna.secret).toBeTruthy();
  expect(await sidebarLinks(vannaPage)).toEqual([
    'Overview',
    'Approvals',
    'Staff accounts',
    'Roles and permissions',
    'Business settings',
  ]);

  // Deactivation ends her session at once.
  await openStaff(page, 'Vanna Sok');
  await page.getByRole('button', { name: 'Deactivate' }).click();
  const confirm = page.getByRole('dialog', { name: 'Deactivate this account?' });
  await confirm.getByLabel('Reason').fill('Left the company');
  await confirm.getByRole('button', { name: 'Deactivate' }).click();
  await expect(
    page.getByText('The account was deactivated and its sessions were ended.'),
  ).toBeVisible();

  await vannaPage.goto(`${ADMIN_URL}/admin/staff`);
  await expect(vannaPage).toHaveURL(/\/admin\/sign-in/);
  await vannaPage.getByLabel('Email address').fill(vanna.email);
  await vannaPage.getByLabel('Password', { exact: true }).fill(vanna.password);
  await vannaPage.getByRole('button', { name: 'Sign in' }).click();
  await expect(vannaPage.getByRole('main').getByRole('alert')).toContainText(
    'The email address or password is not correct.',
  );
  await vannaPage.close();
});
