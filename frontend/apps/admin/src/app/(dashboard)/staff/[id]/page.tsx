import type { RoleView, StaffDetail } from '@commerce/api-client';
import { Badge } from '@commerce/ui';
import type { Metadata } from 'next';
import Link from 'next/link';
import { notFound } from 'next/navigation';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { StaffActions } from '@/components/staff/StaffActions';
import { formatDateTime } from '@/lib/format';
import { hasAny } from '@/lib/navigation';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Staff'))('detailTitle') };
}

/** SCR-A-025 staff details: profile, roles and effective permissions, sessions, and the actions allowed here. */
export default async function StaffDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const t = await getTranslations('Staff');
  const { me } = await requireStaff();
  if (!hasAny(me.permissions, 'STAFF_MANAGE')) {
    return <AccessDenied />;
  }
  const { id } = await params;
  if (!/^[0-9a-f-]{36}$/i.test(id)) {
    notFound();
  }
  const [staff, roles] = await Promise.all([
    load<StaffDetail>(`/admin/staff/${id}`),
    load<RoleView[]>('/admin/roles'),
  ]);
  if (!staff.ok) {
    return staff.status === 404 ? notFound() : <AccessDenied />;
  }
  const s = staff.data;

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-col gap-2">
        <Link href="/staff" className="text-small text-text-link underline">
          {t('back')}
        </Link>
        <h1 className="text-heading-page">{s.fullName}</h1>
        <p className="flex flex-wrap items-center gap-2 text-body text-text-secondary">
          {s.email}
          <Badge tone={s.status === 'ACTIVE' ? 'success' : 'neutral'}>
            {t(`statusValues.${s.status}`)}
          </Badge>
          {!s.passwordSet ? <Badge tone="warning">{t('setupPending')}</Badge> : null}
          {s.self ? <Badge tone="info">{t('you')}</Badge> : null}
        </p>
      </div>

      <section aria-labelledby="facts" className="flex flex-col gap-3">
        <h2 id="facts" className="text-heading-section">
          {t('accountSection')}
        </h2>
        <dl className="grid grid-cols-1 gap-x-6 gap-y-2 sm:grid-cols-[max-content_1fr]">
          <dt className="text-label text-text-secondary">{t('secondFactor')}</dt>
          <dd>{s.secondFactorEnrolled ? t('enrolled') : t('notEnrolled')}</dd>
          <dt className="text-label text-text-secondary">{t('lastSignIn')}</dt>
          <dd>{formatDateTime(s.lastSignInAt)}</dd>
          <dt className="text-label text-text-secondary">{t('activeSessions')}</dt>
          <dd>{s.activeSessions}</dd>
          <dt className="text-label text-text-secondary">{t('createdAt')}</dt>
          <dd>{formatDateTime(s.createdAt)}</dd>
        </dl>
      </section>

      <section aria-labelledby="access" className="flex flex-col gap-3">
        <h2 id="access" className="text-heading-section">
          {t('accessSection')}
        </h2>
        {s.roles.length === 0 ? (
          <p className="text-body text-text-secondary">{t('noRoles')}</p>
        ) : (
          <ul className="flex flex-col gap-1">
            {s.roles.map((role) => (
              <li key={role.roleId} className="text-body">
                {role.name}{' '}
                <span className="text-small text-text-muted">
                  · {t('grantedAt', { date: formatDateTime(role.grantedAt) })}
                </span>
                {role.approvalRequestId ? (
                  <>
                    {' '}
                    <Link
                      href={`/approvals/${role.approvalRequestId}`}
                      className="text-small text-text-link underline"
                    >
                      {t('viaApproval')}
                    </Link>
                  </>
                ) : null}
              </li>
            ))}
          </ul>
        )}
        <details>
          <summary className="cursor-pointer text-label text-text-link underline">
            {t('effectivePermissions', { count: s.effectivePermissions.length })}
          </summary>
          <ul className="mt-2 flex flex-wrap gap-1">
            {s.effectivePermissions.map((p) => (
              <li key={p}>
                <Badge>{p}</Badge>
              </li>
            ))}
          </ul>
        </details>
      </section>

      <StaffActions staff={s} roles={roles.ok ? roles.data : []} />
    </div>
  );
}
