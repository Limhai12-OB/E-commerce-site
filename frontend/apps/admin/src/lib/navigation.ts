/**
 * Dashboard navigation (INFORMATION_ARCHITECTURE.md Section 5.1), shown by permission: a page appears only to staff
 * whose permissions let them use it (the backend checks again on every request). Groups whose pages are built in
 * later milestones are listed as not yet available.
 */
export interface NavigationItem {
  key: 'overview' | 'approvals' | 'audit' | 'staff' | 'roles' | 'settings';
  href: string;
  /** Any one of these is enough; empty means every signed-in staff member. */
  anyOf: readonly string[];
  group: 'overview' | 'approvals' | 'reports' | 'administration';
}

export const navigationItems: readonly NavigationItem[] = [
  { key: 'overview', href: '/', anyOf: [], group: 'overview' },
  {
    key: 'approvals',
    href: '/approvals',
    anyOf: ['ACCESS_APPROVE', 'STAFF_MANAGE'],
    group: 'approvals',
  },
  { key: 'audit', href: '/audit', anyOf: ['AUDIT_VIEW'], group: 'reports' },
  { key: 'staff', href: '/staff', anyOf: ['STAFF_MANAGE'], group: 'administration' },
  {
    key: 'roles',
    href: '/staff/roles',
    anyOf: ['STAFF_MANAGE', 'ACCESS_APPROVE'],
    group: 'administration',
  },
  { key: 'settings', href: '/settings', anyOf: ['SETTINGS_MANAGE'], group: 'administration' },
];

/** Groups of Release 1 whose pages do not exist yet (shown as text, not links). */
export const laterGroups = ['orders', 'fulfillment', 'inventory', 'catalog', 'customers'] as const;

export function navigationFor(permissions: readonly string[]): NavigationItem[] {
  const held = new Set(permissions);
  return navigationItems.filter(
    (item) => item.anyOf.length === 0 || item.anyOf.some((p) => held.has(p)),
  );
}

/** Whether `pathname` is inside the item (the overview only matches exactly; Roles wins over Staff). */
export function isActive(
  item: NavigationItem,
  pathname: string,
  items: readonly NavigationItem[],
): boolean {
  if (item.href === '/') {
    return pathname === '/';
  }
  const inside = pathname === item.href || pathname.startsWith(`${item.href}/`);
  if (!inside) {
    return false;
  }
  // A longer matching item (Roles under Staff) takes precedence.
  return !items.some(
    (other) =>
      other !== item &&
      other.href.length > item.href.length &&
      (pathname === other.href || pathname.startsWith(`${other.href}/`)),
  );
}

export function hasAny(permissions: readonly string[], ...wanted: string[]): boolean {
  return wanted.some((p) => permissions.includes(p));
}
