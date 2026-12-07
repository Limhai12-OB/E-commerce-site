import type { PermissionView, RoleView } from '@commerce/api-client';
import type { Metadata } from 'next';
import Link from 'next/link';
import { notFound } from 'next/navigation';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { RolePermissions } from '@/components/staff/RolePermissions';
import { hasAny } from '@/lib/navigation';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Roles'))('detailTitle') };
}

export default async function RoleDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const t = await getTranslations('Roles');
  const { me } = await requireStaff();
  if (!hasAny(me.permissions, 'STAFF_MANAGE', 'ACCESS_APPROVE')) {
    return <AccessDenied />;
  }
  const { id } = await params;
  if (!/^[0-9a-f-]{36}$/i.test(id)) {
    notFound();
  }
  const [role, catalogue] = await Promise.all([
    load<RoleView>(`/admin/roles/${id}`),
    load<PermissionView[]>('/admin/permissions'),
  ]);
  if (!role.ok) {
    return role.status === 404 ? notFound() : <AccessDenied />;
  }
  const holdsRole = me.roles.some((r) => r.id === role.data.id);
  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <Link href="/staff/roles" className="text-small text-text-link underline">
          {t('back')}
        </Link>
        <h1 className="text-heading-page">{role.data.name}</h1>
        {role.data.description ? (
          <p className="text-body text-text-secondary">{role.data.description}</p>
        ) : null}
        <p className="text-small text-text-muted">
          {t('holders', { count: role.data.activeHolders })}
        </p>
      </div>
      <RolePermissions
        role={role.data}
        catalogue={catalogue.ok ? catalogue.data : []}
        editable={hasAny(me.permissions, 'STAFF_MANAGE') && !holdsRole}
        reasonNotEditable={holdsRole ? t('ownRole') : t('readOnly')}
      />
    </div>
  );
}
