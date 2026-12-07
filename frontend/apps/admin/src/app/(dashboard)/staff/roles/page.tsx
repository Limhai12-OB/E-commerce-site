import type { RoleView } from '@commerce/api-client';
import type { Metadata } from 'next';
import Link from 'next/link';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { hasAny } from '@/lib/navigation';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Roles'))('title') };
}

/**
 * SCR-A-026 Roles and permissions. The reference roles are proposals (BA-003). Creating a role (EP-ROL-02, empty, then
 * widened through approval) is available in the API; this page lists roles and links to their permissions.
 */
export default async function RolesPage() {
  const t = await getTranslations('Roles');
  const { me } = await requireStaff();
  if (!hasAny(me.permissions, 'STAFF_MANAGE', 'ACCESS_APPROVE')) {
    return <AccessDenied />;
  }
  const roles = await load<RoleView[]>('/admin/roles');
  if (!roles.ok) {
    return <AccessDenied />;
  }
  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('intro')}</p>
      </div>
      <ul className="grid gap-3 md:grid-cols-2">
        {roles.data.map((role) => (
          <li
            key={role.id}
            className="flex flex-col gap-1 rounded-lg border border-border-default bg-surface-default p-4"
          >
            <Link
              href={`/staff/roles/${role.id}`}
              className="text-body-strong text-text-link underline"
            >
              {role.name}
            </Link>
            {role.description ? (
              <p className="text-small text-text-secondary">{role.description}</p>
            ) : null}
            <p className="text-small text-text-muted">
              {t('summary', { permissions: role.permissions.length, holders: role.activeHolders })}
            </p>
          </li>
        ))}
      </ul>
    </div>
  );
}
