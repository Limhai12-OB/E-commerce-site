import type { ReactNode } from 'react';

import { AdminShell } from '@/components/AdminShell';
import { laterGroups, navigationFor } from '@/lib/navigation';
import { requireStaff } from '@/lib/server-api';

/**
 * Every dashboard page: checked on the server against the backend before anything renders (Task 14 brief Section
 * 22). Navigation is built from the staff member's effective permissions.
 */
export default async function DashboardLayout({ children }: { children: ReactNode }) {
  const { me, session } = await requireStaff();
  return (
    <AdminShell
      staff={{ fullName: me.fullName, email: me.email }}
      items={navigationFor(me.permissions).map(({ key, href }) => ({ key, href }))}
      later={[...laterGroups]}
      idleTimeoutSeconds={session.idleTimeoutSeconds}
      absoluteExpiresAt={session.absoluteExpiresAt}
    >
      {children}
    </AdminShell>
  );
}
