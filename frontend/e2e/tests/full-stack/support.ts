import { execFileSync } from 'node:child_process';
import { createHash, createHmac } from 'node:crypto';
import { existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname } from 'node:path';

import {
  expect,
  type APIRequestContext,
  type Browser,
  type BrowserContext,
  type Page,
} from '@playwright/test';

import { ADMIN_URL, STOREFRONT_URL } from '../../playwright.config';

export const MAILPIT_URL = process.env.MAILPIT_URL ?? 'http://localhost:8025';

export function required(name: string): string {
  const value = process.env[name];
  if (!value) {
    throw new Error(`${name} is not set; run scripts/e2e-stack.sh`);
  }
  return value;
}

/** A unique address for this run, so messages from earlier runs in Mailpit are never picked up. */
export function uniqueEmail(prefix: string): string {
  return `${prefix}-${Date.now()}-${Math.floor(Math.random() * 1e6)}@e2e.example.test`;
}

// ---- Time-based one-time passwords (RFC 6238, SHA-1, 6 digits, 30 seconds) --------------------------------------

function base32(secret: string): Buffer {
  const alphabet = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ234567';
  let bits = '';
  for (const char of secret.replace(/[\s=]/g, '').toUpperCase()) {
    const index = alphabet.indexOf(char);
    if (index < 0) throw new Error('invalid Base32');
    bits += index.toString(2).padStart(5, '0');
  }
  const bytes: number[] = [];
  for (let i = 0; i + 8 <= bits.length; i += 8) bytes.push(parseInt(bits.slice(i, i + 8), 2));
  return Buffer.from(bytes);
}

export function totp(secret: string, step = Math.floor(Date.now() / 30_000)): string {
  const counter = Buffer.alloc(8);
  counter.writeBigUInt64BE(BigInt(step));
  const hmac = createHmac('sha1', base32(secret)).update(counter).digest();
  const offset = hmac[hmac.length - 1]! & 0x0f;
  const value = (hmac.readUInt32BE(offset) & 0x7fffffff) % 1_000_000;
  return value.toString().padStart(6, '0');
}

/**
 * Last time step used per secret. Kept in a file, because Playwright starts a new worker after a failed test and the
 * server refuses a step it has already accepted (replay protection). Keys are hashes, not the secrets.
 */
const STEPS_FILE = new URL('../../test-results/.e2e-totp-steps.json', import.meta.url).pathname;

function usedSteps(): Record<string, number> {
  return existsSync(STEPS_FILE)
    ? (JSON.parse(readFileSync(STEPS_FILE, 'utf8')) as Record<string, number>)
    : {};
}

/** A code from a time step after any used before for this secret (the server refuses a step twice). */
export async function freshTotp(secret: string): Promise<string> {
  const key = createHash('sha256').update(secret).digest('hex').slice(0, 16);
  for (;;) {
    const step = Math.floor(Date.now() / 30_000);
    const steps = usedSteps();
    if ((steps[key] ?? -1) < step) {
      steps[key] = step;
      mkdirSync(dirname(STEPS_FILE), { recursive: true });
      writeFileSync(STEPS_FILE, JSON.stringify(steps), { mode: 0o600 });
      return totp(secret, step);
    }
    await new Promise((resolve) => setTimeout(resolve, 30_000 - (Date.now() % 30_000) + 200));
  }
}

// ---- Mailpit (local notification channel) -------------------------------------------------------------------------

interface MailSummary {
  ID: string;
  Subject: string;
  To: { Address: string }[];
}

/** The newest message sent to `address`, waiting for the delivery worker; returns its plain text. */
/** The newest message to an address whose subject matches, waiting for the outbox to deliver it. */
export async function latestMessageTo(
  request: APIRequestContext,
  address: string,
  subject: RegExp,
): Promise<{ subject: string; text: string }> {
  let found: MailSummary | undefined;
  await expect
    .poll(
      async () => {
        const response = await request.get(`${MAILPIT_URL}/api/v1/search`, {
          params: { query: `to:"${address}"` },
        });
        const body = (await response.json()) as { messages: MailSummary[] };
        found = body.messages.find((m) => subject.test(m.Subject));
        return Boolean(found);
      },
      { timeout: 30_000, intervals: [500, 1000] },
    )
    .toBe(true);
  const message = await request.get(`${MAILPIT_URL}/api/v1/message/${found!.ID}`);
  const body = (await message.json()) as { Subject: string; Text: string };
  return { subject: body.Subject, text: body.Text };
}

export async function messageCount(request: APIRequestContext, address: string): Promise<number> {
  const response = await request.get(`${MAILPIT_URL}/api/v1/search`, {
    params: { query: `to:"${address}"` },
  });
  return ((await response.json()) as { messages: unknown[] }).messages.length;
}

// ---- Database (read-only checks of the real result) ---------------------------------------------------------------

/** Runs a read-only query in the end-to-end database through the local PostgreSQL container; returns rows as text. */
export function sql(query: string): string[] {
  const output = execFileSync(
    'docker',
    [
      'compose',
      'exec',
      '-T',
      'postgres',
      'psql',
      '-U',
      'postgres',
      '-d',
      required('E2E_DB'),
      '-At',
      '-v',
      'ON_ERROR_STOP=1',
      '-c',
      `set search_path to commerce; ${query}`,
    ],
    { cwd: new URL('../../../..', import.meta.url).pathname, encoding: 'utf8' },
  );
  return output.split('\n').filter((line) => line !== '' && line !== 'SET');
}

/** Single-quoted SQL literal. */
export function literal(value: string): string {
  return `'${value.replace(/'/g, "''")}'`;
}

// ---- Direct API calls with the browser's session (to test refusals the UI never offers) --------------------------

export async function csrfToken(context: BrowserContext, name: string): Promise<string> {
  const cookie = (await context.cookies()).find((c) => c.name === name);
  if (!cookie) throw new Error(`no ${name} cookie`);
  return cookie.value;
}

export async function adminPost(
  page: Page,
  path: string,
  data: unknown,
  headers: Record<string, string> = {},
) {
  await page.request.get(`${ADMIN_URL}/api/v1/admin/auth/session`);
  const token = await csrfToken(page.context(), 'ADM-XSRF-TOKEN');
  return page.request.post(`${ADMIN_URL}/api/v1${path}`, {
    data,
    headers: { 'X-XSRF-TOKEN': token, Origin: ADMIN_URL, ...headers },
  });
}

// ---- Staff sign-in through the dashboard ----------------------------------------------------------------------------

export interface StaffCredentials {
  email: string;
  password: string;
  /** Base32 authenticator secret once enrolled. */
  secret?: string;
}

/** Signs in through SCR-A-001; enrols the second factor when required (recording the secret) or enters a code. */
export async function staffSignIn(page: Page, staff: StaffCredentials): Promise<void> {
  await page.goto(`${ADMIN_URL}/admin/sign-in`);
  await page.getByLabel('Email address').fill(staff.email);
  await page.getByLabel('Password', { exact: true }).fill(staff.password);
  await page.getByRole('button', { name: 'Sign in' }).click();
  await page.waitForURL(/\/admin(\/sign-in\/second-factor|\/second-factor-enrollment)?(\?.*)?$/);
  if (page.url().includes('/second-factor-enrollment')) {
    await enrol(page, staff);
  } else if (page.url().includes('/sign-in/second-factor')) {
    await page.getByLabel('Authentication code').fill(await freshTotp(staff.secret!));
    await page.getByRole('button', { name: 'Verify' }).click();
  }
  await expect(page.getByRole('button', { name: 'Sign out' })).toBeVisible();
}

export async function enrol(page: Page, staff: StaffCredentials): Promise<string[]> {
  await page.getByRole('button', { name: 'Start setup' }).click();
  await expect(page.getByRole('img', { name: 'QR code for your authenticator app' })).toBeVisible();
  await page.getByText('Cannot scan? Show the setup key').click();
  staff.secret = ((await page.getByTestId('totp-secret').textContent()) ?? '').replace(/\s/g, '');
  await page.getByLabel('Code from the app').fill(await freshTotp(staff.secret));
  await page.getByRole('button', { name: 'Finish setup' }).click();
  await expect(page.getByTestId('recovery-codes')).toBeVisible();
  const codes = (await page.getByTestId('recovery-codes').locator('li').allTextContents()).map(
    (c) => c.trim(),
  );
  expect(codes.length).toBeGreaterThanOrEqual(8);
  await page.getByLabel('I have stored these codes somewhere safe.').check();
  await page.getByRole('button', { name: 'Continue' }).click();
  return codes;
}

export async function staffSignOut(page: Page): Promise<void> {
  await page.getByRole('banner').getByRole('button', { name: 'Sign out' }).click();
  await expect(page).toHaveURL(/\/admin\/sign-in\?notice=signed-out/);
}

// ---- Dashboard steps shared by the staff and approval flows ------------------------------------------------------

export async function completeSetup(
  browser: Browser,
  link: string,
  password: string,
): Promise<void> {
  const page = await browser.newPage();
  await page.goto(link);
  await expect(page.getByLabel('New password', { exact: true })).toBeVisible();
  expect(page.url()).not.toContain('token=');
  await page.getByLabel('New password', { exact: true }).fill(password);
  await page.getByLabel('Repeat the password').fill(password);
  await page.getByRole('button', { name: 'Set password' }).click();
  await expect(page.getByText('Your password is set.')).toBeVisible();
  await page.close();
}

export async function openStaff(page: Page, name: string): Promise<void> {
  await page.goto(`${ADMIN_URL}/admin/staff?q=${encodeURIComponent(name)}`);
  await page.getByRole('link', { name }).click();
  await expect(page.getByRole('heading', { level: 1, name })).toBeVisible();
}

export async function decideFirst(
  page: Page,
  queue: string,
  action: 'Approve' | 'Reject',
): Promise<void> {
  await page.goto(`${ADMIN_URL}/admin/approvals?queue=${queue}`);
  await page.getByRole('link', { name: 'Grant access' }).first().click();
  await page.getByRole('button', { name: action }).click();
  await page.getByRole('dialog').getByRole('button', { name: action }).click();
  await expect(
    page.getByText(
      action === 'Approve' ? /Approved\. It is now waiting/ : 'The request was rejected.',
    ),
  ).toBeVisible();
}

export { ADMIN_URL, STOREFRONT_URL };
