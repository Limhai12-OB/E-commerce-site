import { expect, test, type Page } from '@playwright/test';

import { loadState, saveState } from './state';
import {
  adminPost,
  ADMIN_URL,
  literal,
  sql,
  staffSignIn,
  uniqueEmail,
  type StaffCredentials,
  completeSetup,
  decideFirst,
  openStaff,
} from './support';

/**
 * Approval flows of the Task 14 brief Section 28 with separate actors and the real ACCESS_GRANT operation (no no-op
 * handler): requester, approver, and executor are different people; refusals are checked at the API, where the UI
 * offers no button.
 */
test.describe.configure({ mode: 'serial' });

const state = loadState();
const kosal: StaffCredentials = {
  email: uniqueEmail('kosal'),
  password: 'two roles held after the approval',
};
const bopha: StaffCredentials = {
  email: uniqueEmail('bopha'),
  password: 'the subject of the request here',
};

function requestIds(subjectEmail: string, state: string): string[] {
  return sql(`select a.id from approval_request a join staff_account s on s.id = a.subject_id
    where s.email = ${literal(subjectEmail)} and a.state = ${literal(state)} order by a.requested_at`);
}

async function version(page: Page, id: string): Promise<number> {
  const response = await page.request.get(`${ADMIN_URL}/api/v1/admin/approvals/${id}`);
  expect(response.ok()).toBe(true);
  return ((await response.json()) as { version: number }).version;
}

test('the requester cannot approve; the approver approves; the approver cannot execute; another person executes', async ({
  page,
  browser,
}) => {
  await staffSignIn(page, state.admin);
  saveState(state);

  // Two staff accounts; Kosal will hold both Administrator and Business Owner.
  for (const [name, person] of [
    ['Kosal Chea', kosal],
    ['Bopha Lim', bopha],
  ] as const) {
    const created = await adminPost(
      page,
      '/admin/staff',
      { email: person.email, fullName: name },
      { 'Idempotency-Key': `e2e-create-${person.email.replace(/[^A-Za-z0-9]/g, '-')}` },
    );
    expect(created.status()).toBe(201);
    const { setupLink } = (await created.json()) as { setupLink: { url: string } };
    await completeSetup(browser, setupLink.url, person.password);
  }

  // 1. A sensitive operation request (ACCESS_GRANT), made by the administrator through the dashboard.
  await openStaff(page, 'Kosal Chea');
  await page.getByRole('button', { name: 'Change roles' }).click();
  const dialog = page.getByRole('dialog', { name: 'Change roles' });
  await dialog.getByRole('checkbox', { name: /^Administrator/ }).check();
  await dialog.getByRole('checkbox', { name: /^Business Owner/ }).check();
  await dialog.getByLabel('Reason').fill('Kosal becomes deputy owner');
  await dialog.getByRole('button', { name: 'Submit changes' }).click();
  await expect(page.getByText(/2 role requests are waiting for approval/)).toBeVisible();
  const pending = requestIds(kosal.email, 'PENDING');
  expect(pending).toHaveLength(2);

  // 2. The requester has no way to approve: no button, and the API refuses.
  await page.goto(`${ADMIN_URL}/admin/approvals/${pending[0]}`);
  await expect(page.getByRole('button', { name: 'Approve' })).toHaveCount(0);
  const selfApproval = await adminPost(
    page,
    `/admin/approvals/${pending[0]}/decision`,
    { decision: 'APPROVE' },
    { 'If-Match': `"v${await version(page, pending[0]!)}"` },
  );
  expect(selfApproval.status()).toBe(403);

  // 3. The owner (independent, holds ACCESS_APPROVE) approves both.
  const owner = await browser.newPage();
  await staffSignIn(owner, state.owner);
  saveState(state);
  await decideFirst(owner, 'AWAITING_MY_DECISION', 'Approve');
  await decideFirst(owner, 'AWAITING_MY_DECISION', 'Approve');
  expect(requestIds(kosal.email, 'APPROVED')).toHaveLength(2);

  // 4. The approver cannot carry it out.
  const approverExecutes = await adminPost(
    owner,
    `/admin/approvals/${pending[0]}/execution`,
    undefined,
    { 'If-Match': `"v${await version(owner, pending[0]!)}"` },
  );
  expect(approverExecutes.status()).toBe(403);
  await owner.goto(`${ADMIN_URL}/admin/approvals/${pending[0]}`);
  await expect(owner.getByRole('button', { name: 'Carry out' })).toHaveCount(0);

  // 5. The administrator (requester; this policy does not require a third person) carries out both.
  for (const id of pending) {
    await page.goto(`${ADMIN_URL}/admin/approvals/${id}`);
    await page.getByRole('button', { name: 'Carry out' }).click();
    await page.getByRole('dialog').getByRole('button', { name: 'Carry out' }).click();
    await expect(page.getByText('The change was carried out.')).toBeVisible();
  }

  // 6. The real result in the database.
  expect(
    sql(`select r.code from staff_role_assignment sr join role r on r.id = sr.role_id join staff_account s on s.id = sr.staff_id
      where s.email = ${literal(kosal.email)} order by r.code`),
  ).toEqual(['ADMINISTRATOR', 'BUSINESS_OWNER']);
  expect(
    sql(
      `select count(*) from approval_request where id in (${pending.map(literal).join(',')}) and state = 'EXECUTED' and executed_by is not null`,
    ),
  ).toEqual(['2']);

  // 7. Audit history of the request, as the owner sees it.
  await owner.goto(`${ADMIN_URL}/admin/approvals/${pending[0]}`);
  const history = owner.getByRole('region', { name: 'History' });
  await expect(history).toContainText('Approval requested');
  await expect(history).toContainText('Approval executed');
  expect(
    sql(
      `select action from audit_record where resource_type = 'APPROVAL_REQUEST' and resource_id = ${literal(pending[0]!)} order by sequence_number`,
    ),
  ).toEqual(
    expect.arrayContaining(['APPROVAL_REQUESTED', 'APPROVAL_APPROVED', 'APPROVAL_EXECUTED']),
  );

  // 8. A second execution is refused and changes nothing.
  const again = await adminPost(page, `/admin/approvals/${pending[0]}/execution`, undefined, {
    'If-Match': `"v${await version(page, pending[0]!)}"`,
  });
  expect(again.status()).toBe(409);
  expect(((await again.json()) as { code: string }).code).toBe('INVALID_STATE');
  await owner.close();
});

test('a person holding both permissions cannot approve their own request, nor execute what they approved', async ({
  page,
  browser,
}) => {
  // Kosal now holds ACCESS_APPROVE and STAFF_MANAGE, so the separation rules themselves are exercised.
  const kosalPage = await browser.newPage();
  await staffSignIn(kosalPage, kosal);
  state.others = { ...state.others, kosal };
  saveState(state);
  const own = await adminPost(
    kosalPage,
    `/admin/staff/${sql(`select id from staff_account where email = ${literal(bopha.email)}`)[0]}/role-change-requests`,
    {
      grant: [sql("select id from role where code = 'ORDER_MANAGER'")[0]],
      remove: [],
      reason: 'Bopha handles orders',
    },
  );
  expect(own.status()).toBe(202);
  const ownRequest = ((await own.json()) as { grantRequests: { id: string; version: number }[] })
    .grantRequests[0]!;
  const selfApproval = await adminPost(
    kosalPage,
    `/admin/approvals/${ownRequest.id}/decision`,
    { decision: 'APPROVE' },
    { 'If-Match': `"v${ownRequest.version}"` },
  );
  expect(selfApproval.status()).toBe(403);
  expect(((await selfApproval.json()) as { code: string }).code).toBe('SELF_APPROVAL_NOT_ALLOWED');

  // The administrator requests another grant, which Kosal approves and then tries to carry out.
  await staffSignIn(page, state.admin);
  const byAdmin = await adminPost(
    page,
    `/admin/staff/${sql(`select id from staff_account where email = ${literal(bopha.email)}`)[0]}/role-change-requests`,
    {
      grant: [sql("select id from role where code = 'CUSTOMER_SUPPORT'")[0]],
      remove: [],
      reason: 'Bopha also answers customers',
    },
  );
  expect(byAdmin.status()).toBe(202);
  const request = ((await byAdmin.json()) as { grantRequests: { id: string; version: number }[] })
    .grantRequests[0]!;
  const approved = await adminPost(
    kosalPage,
    `/admin/approvals/${request.id}/decision`,
    { decision: 'APPROVE' },
    { 'If-Match': `"v${request.version}"` },
  );
  expect(approved.status()).toBe(200);
  const approvedVersion = ((await approved.json()) as { version: number }).version;
  const approverExecutes = await adminPost(
    kosalPage,
    `/admin/approvals/${request.id}/execution`,
    undefined,
    { 'If-Match': `"v${approvedVersion}"` },
  );
  expect(approverExecutes.status()).toBe(403);
  expect(((await approverExecutes.json()) as { code: string }).code).toBe(
    'APPROVER_CANNOT_EXECUTE',
  );

  const executed = await adminPost(page, `/admin/approvals/${request.id}/execution`, undefined, {
    'If-Match': `"v${approvedVersion}"`,
  });
  expect(executed.status()).toBe(200);
  expect(
    sql(
      `select r.code from staff_role_assignment sr join role r on r.id = sr.role_id join staff_account s on s.id = sr.staff_id where s.email = ${literal(bopha.email)}`,
    ),
  ).toEqual(['CUSTOMER_SUPPORT']);
  await kosalPage.close();
});
