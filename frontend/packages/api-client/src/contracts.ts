/**
 * Request and response shapes of the Milestone 1 endpoints (docs/07-api/API_SPECIFICATION.md, Task 14 amendments),
 * and typed calls for them. Field names follow the backend's JSON exactly.
 */
import type { ApiClient, ApiResponse } from './client';

export type Locale = 'km' | 'en';
export type Iso = string;

// ---- Customer (storefront) ---------------------------------------------------------------------------------------

export interface CustomerSession {
  authenticated: boolean;
  customer: { id: string; fullName: string; preferredLocale: Locale } | null;
  absoluteExpiresAt: Iso | null;
  idleTimeoutSeconds: number;
}

export interface CustomerAccount {
  id: string;
  email: string;
  fullName: string;
  phone: string | null;
  preferredLocale: Locale;
  contactVerified: boolean;
  createdAt: Iso;
  version: number;
}

export interface Registration {
  email: string;
  password: string;
  fullName: string;
  phone?: string;
  preferredLocale: Locale;
}

export interface AccountChanges {
  fullName?: string;
  phone?: string | null;
  preferredLocale?: Locale;
}

export function storeApi(client: ApiClient) {
  return {
    session: (signal?: AbortSignal) =>
      client.get<CustomerSession>('/store/session', signal ? { signal } : {}),
    register: (body: Registration) => client.post<undefined>('/store/auth/registrations', body),
    signIn: (email: string, password: string) =>
      client.post<undefined>('/store/auth/sessions', { email, password }),
    signOut: () => client.delete<undefined>('/store/auth/sessions/current'),
    requestRecovery: (email: string) =>
      client.post<undefined>('/store/auth/recovery-requests', { email }),
    completeRecovery: (token: string, newPassword: string) =>
      client.post<undefined>('/store/auth/recovery-completions', { token, newPassword }),
    account: (): Promise<ApiResponse<CustomerAccount>> =>
      client.exchange<CustomerAccount>('/store/account'),
    updateAccount: (changes: AccountChanges, ifMatch: string) =>
      client.exchange<CustomerAccount>('/store/account', {
        method: 'PATCH',
        body: changes,
        ifMatch,
      }),
    changePassword: (currentPassword: string, newPassword: string) =>
      client.post<undefined>('/store/account/password', { currentPassword, newPassword }),
  };
}

// ---- Staff (dashboard) -------------------------------------------------------------------------------------------

export type StaffStage = 'SECOND_FACTOR' | 'ENROLLMENT' | 'FULL';

export interface StaffSession {
  authenticated: boolean;
  stage: StaffStage | null;
  absoluteExpiresAt: Iso | null;
  idleTimeoutSeconds: number;
}

export interface RoleRef {
  id: string;
  code: string;
  name: string;
}

export interface StaffMe {
  id: string;
  email: string;
  fullName: string;
  roles: RoleRef[];
  permissions: string[];
  secondFactor: { enrolled: boolean; required: boolean; remainingRecoveryCodes: number };
  session: StaffSession;
}

export interface Enrollment {
  secret: string;
  otpauthUri: string;
  digits: number;
  periodSeconds: number;
}

export interface EnrollmentResult {
  recoveryCodes: string[];
  session: StaffSession;
}

export interface PageInfo {
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Page<T> {
  items: T[];
  page: PageInfo;
}

export type StaffStatus = 'ACTIVE' | 'DISABLED';

export interface StaffSummary {
  id: string;
  email: string;
  fullName: string;
  status: StaffStatus;
  roles: RoleRef[];
  passwordSet: boolean;
  secondFactorEnrolled: boolean;
  lastSignInAt: Iso | null;
}

export interface StaffDetail {
  id: string;
  email: string;
  fullName: string;
  status: StaffStatus;
  passwordSet: boolean;
  secondFactorEnrolled: boolean;
  lastSignInAt: Iso | null;
  createdAt: Iso;
  version: number;
  roles: {
    roleId: string;
    code: string;
    name: string;
    grantedAt: Iso;
    approvalRequestId: string | null;
  }[];
  effectivePermissions: string[];
  activeSessions: number;
  self: boolean;
}

export interface SetupLink {
  url: string;
  expiresAt: Iso;
}

export interface RoleView {
  id: string;
  code: string;
  name: string;
  description: string | null;
  permissions: string[];
  activeHolders: number;
  version: number;
}

export interface PermissionView {
  code: string;
  group: string;
  description: string;
  sensitive: boolean;
  assignable: boolean;
  pendingDecision: string | null;
}

export type ApprovalState =
  'PENDING' | 'APPROVED' | 'REJECTED' | 'EXECUTED' | 'WITHDRAWN' | 'EXPIRED';

export interface Person {
  id: string;
  name: string | null;
}

export interface ApprovalView {
  id: string;
  operationType: string;
  subjectType: string;
  subjectId: string;
  proposal: Record<string, unknown>;
  reason: string;
  state: ApprovalState;
  requestedBy: Person;
  requestedAt: Iso;
  decidedBy: Person | null;
  decidedAt: Iso | null;
  decisionReason: string | null;
  executedBy: Person | null;
  executedAt: Iso | null;
  distinctExecutorRequired: boolean;
  version: number;
  allowedActions: { approve: boolean; reject: boolean; execute: boolean; withdraw: boolean };
}

export type ApprovalQueue = 'AWAITING_MY_DECISION' | 'MINE' | 'AWAITING_EXECUTION' | 'ALL';

export interface AuditRecord {
  id: string;
  sequenceNumber: number;
  occurredAt: Iso;
  actorType: 'STAFF' | 'CUSTOMER' | 'GUEST' | 'SYSTEM';
  actorId: string | null;
  actorName: string | null;
  action: string;
  outcome: 'SUCCESS' | 'FAILURE' | 'DENIED';
  resourceType: string;
  resourceId: string | null;
  previousValues: Record<string, unknown> | null;
  newValues: Record<string, unknown> | null;
  reason: string | null;
  approvalRequestId: string | null;
  correlationId: string | null;
}

export interface AuditPage {
  items: AuditRecord[];
  nextCursor: string | null;
}

export interface SettingView {
  key: string;
  value: unknown;
  /** UNDECIDED: the business decision the setting depends on is open; it cannot be edited. */
  status: 'SET' | 'NOT_SET' | 'UNDECIDED';
  schema: string;
  visibility: 'PUBLIC' | 'INTERNAL';
  editable: boolean;
  approvalRequired: boolean;
  dependency: string | null;
  requirement: string | null;
  description: string;
  updatedBy: Person | null;
  updatedAt: Iso | null;
  version: number;
}

/** Version string as the backend sends it in ETag and expects in If-Match. */
export function etagOf(version: number): string {
  return `"v${version}"`;
}

export function adminApi(client: ApiClient) {
  return {
    session: () => client.get<StaffSession>('/admin/auth/session'),
    signIn: (email: string, password: string) =>
      client.post<StaffSession>('/admin/auth/sessions', { email, password }),
    verifySecondFactor: (code: string) =>
      client.post<StaffSession>('/admin/auth/sessions/current/second-factor', { code }),
    signOut: () => client.delete<undefined>('/admin/auth/sessions/current'),
    completeCredentialSetup: (token: string, password: string) =>
      client.post<undefined>('/admin/auth/credential-setups', { token, password }),
    me: () => client.get<StaffMe>('/admin/me'),
    beginEnrollment: () => client.post<Enrollment>('/admin/me/second-factor-enrollment'),
    confirmEnrollment: (code: string) =>
      client.post<EnrollmentResult>('/admin/me/second-factor-enrollment/confirmation', { code }),
    regenerateRecoveryCodes: (code: string) =>
      client.post<{ recoveryCodes: string[] }>('/admin/me/recovery-codes', { code }),
    changePassword: (currentPassword: string, newPassword: string) =>
      client.post<undefined>('/admin/me/password', { currentPassword, newPassword }),

    createStaff: (email: string, fullName: string, idempotencyKey: string) =>
      client.post<{ staff: StaffDetail; setupLink?: SetupLink }>(
        '/admin/staff',
        { email, fullName },
        { idempotencyKey },
      ),
    updateStaff: (id: string, version: number, changes: { email?: string; fullName?: string }) =>
      client.patch<StaffDetail>(`/admin/staff/${id}`, changes, { ifMatch: etagOf(version) }),
    deactivateStaff: (id: string, version: number, reason: string) =>
      client.post<StaffDetail>(
        `/admin/staff/${id}/deactivation`,
        { reason },
        { ifMatch: etagOf(version) },
      ),
    reactivateStaff: (id: string, version: number, reason: string) =>
      client.post<StaffDetail>(
        `/admin/staff/${id}/reactivation`,
        { reason },
        { ifMatch: etagOf(version) },
      ),
    revokeSessions: (id: string, reason: string) =>
      client.post<{ sessionsEnded: number }>(`/admin/staff/${id}/session-revocations`, { reason }),
    issueSetupLink: (id: string, reason: string) =>
      client.post<SetupLink>(`/admin/staff/${id}/credential-setups`, { reason }),
    changeRoles: (id: string, grant: string[], remove: string[], reason: string) =>
      client.post<{ grantRequests: ApprovalView[]; removedRoles: string[] }>(
        `/admin/staff/${id}/role-change-requests`,
        { grant, remove, reason },
      ),
    requestSecondFactorReset: (id: string, reason: string) =>
      client.post<ApprovalView>(`/admin/staff/${id}/second-factor-reset-requests`, { reason }),

    setRolePermissions: (id: string, version: number, permissions: string[], reason: string) =>
      client.put<{ role: RoleView; removed: string[]; grantRequest: ApprovalView | null }>(
        `/admin/roles/${id}/permissions`,
        { permissions, reason },
        { ifMatch: etagOf(version) },
      ),

    decide: (id: string, version: number, decision: 'APPROVE' | 'REJECT', reason?: string) =>
      client.post<ApprovalView>(
        `/admin/approvals/${id}/decision`,
        reason ? { decision, reason } : { decision },
        { ifMatch: etagOf(version) },
      ),
    execute: (id: string, version: number) =>
      client.post<ApprovalView & { result?: Record<string, unknown> }>(
        `/admin/approvals/${id}/execution`,
        undefined,
        { ifMatch: etagOf(version) },
      ),
    withdraw: (id: string, version: number) =>
      client.post<ApprovalView>(`/admin/approvals/${id}/withdrawal`, undefined, {
        ifMatch: etagOf(version),
      }),

    updateSetting: (key: string, version: number, value: unknown) =>
      client.put<SettingView>(
        `/admin/settings/${encodeURIComponent(key)}`,
        { value },
        {
          ifMatch: etagOf(version),
        },
      ),
  };
}
