/**
 * Release 1 sidebar groups in the order of INFORMATION_ARCHITECTURE.md Section 5.1. Finance is not shown in Release 1
 * (SEL-42). Only the overview exists in Task 13; the other groups are listed as not yet available, and each will link
 * to its first page when that page is built.
 */
export const navigationGroups = [
  { key: 'overview', href: '/', available: true },
  { key: 'orders', href: '/orders', available: false },
  { key: 'fulfillment', href: '/fulfillment/delivery', available: false },
  { key: 'inventory', href: '/inventory', available: false },
  { key: 'catalog', href: '/catalog/products', available: false },
  { key: 'customers', href: '/customers', available: false },
  { key: 'approvals', href: '/approvals', available: false },
  { key: 'reports', href: '/reports', available: false },
  { key: 'administration', href: '/staff', available: false },
] as const;

export type NavigationGroupKey = (typeof navigationGroups)[number]['key'];
