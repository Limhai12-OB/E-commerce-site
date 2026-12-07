import { describe, expect, it } from 'vitest';

import { hasAny, isActive, navigationFor, navigationItems } from './navigation';

describe('permission-aware navigation', () => {
  it('shows only the overview without permissions', () => {
    expect(navigationFor([]).map((i) => i.key)).toEqual(['overview']);
  });

  it('maps each page to the permissions the backend checks', () => {
    expect(navigationFor(['AUDIT_VIEW']).map((i) => i.key)).toEqual(['overview', 'audit']);
    expect(navigationFor(['ACCESS_APPROVE']).map((i) => i.key)).toEqual([
      'overview',
      'approvals',
      'roles',
    ]);
    expect(navigationFor(['SETTINGS_MANAGE']).map((i) => i.key)).toEqual(['overview', 'settings']);
    expect(navigationFor(['STAFF_MANAGE']).map((i) => i.key)).toEqual([
      'overview',
      'approvals',
      'staff',
      'roles',
    ]);
  });

  it('ignores unknown permissions', () => {
    expect(navigationFor(['ORDER_VIEW', 'NOT_A_PERMISSION']).map((i) => i.key)).toEqual([
      'overview',
    ]);
  });

  it('marks the most specific page as current', () => {
    const staff = navigationItems.find((i) => i.key === 'staff')!;
    const roles = navigationItems.find((i) => i.key === 'roles')!;
    const overview = navigationItems.find((i) => i.key === 'overview')!;
    expect(isActive(staff, '/staff/123', navigationItems)).toBe(true);
    expect(isActive(staff, '/staff/roles/1', navigationItems)).toBe(false);
    expect(isActive(roles, '/staff/roles/1', navigationItems)).toBe(true);
    expect(isActive(overview, '/', navigationItems)).toBe(true);
    expect(isActive(overview, '/audit', navigationItems)).toBe(false);
    expect(isActive(staff, '/staffing', navigationItems)).toBe(false);
  });

  it('checks any-of permissions', () => {
    expect(hasAny(['A', 'B'], 'C', 'B')).toBe(true);
    expect(hasAny(['A'], 'C')).toBe(false);
  });
});
