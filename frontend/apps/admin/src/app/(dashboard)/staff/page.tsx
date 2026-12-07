import type { Page, RoleView, StaffSummary } from '@commerce/api-client';
import { Badge, EmptyState, Pagination } from '@commerce/ui';
import type { Metadata } from 'next';
import Link from 'next/link';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { formatDateTime } from '@/lib/format';
import { hasAny } from '@/lib/navigation';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Staff'))('title') };
}

interface Props {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}

function param(value: string | string[] | undefined): string | undefined {
  return typeof value === 'string' && value.trim() !== '' ? value.trim() : undefined;
}

/** SCR-A-025 Staff accounts: search by name or email, filter by status and role. */
export default async function StaffListPage({ searchParams }: Props) {
  const t = await getTranslations('Staff');
  const { me } = await requireStaff();
  if (!hasAny(me.permissions, 'STAFF_MANAGE')) {
    return <AccessDenied />;
  }
  const query = await searchParams;
  const q = param(query.q);
  const status = param(query.status);
  const roleId = param(query.roleId);
  const page = Math.max(0, Number(param(query.page) ?? 0) || 0);
  const [list, roles] = await Promise.all([
    load<Page<StaffSummary>>('/admin/staff', { q, status, roleId, page, size: 25 }),
    load<RoleView[]>('/admin/roles'),
  ]);
  if (!list.ok) {
    return <AccessDenied />;
  }
  const pageHref = (n: number) => {
    const params = new URLSearchParams();
    if (q) params.set('q', q);
    if (status) params.set('status', status);
    if (roleId) params.set('roleId', roleId);
    if (n > 0) params.set('page', String(n));
    const text = params.toString();
    return `/staff${text ? `?${text}` : ''}`;
  };
  const info = list.data.page;

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-heading-page">{t('title')}</h1>
        <Link
          href="/staff/new"
          className="inline-flex min-h-control-md items-center rounded-md bg-brand-primary px-4 text-button text-text-on-brand hover:bg-brand-primary-hover"
        >
          {t('add')}
        </Link>
      </div>
      <form
        role="search"
        aria-label={t('filters')}
        className="flex flex-wrap items-end gap-3"
        method="get"
      >
        <label className="flex flex-col gap-1 text-label">
          {t('search')}
          <input
            name="q"
            type="search"
            defaultValue={q}
            maxLength={100}
            className="min-h-control-sm rounded-md border border-border-strong px-3"
          />
        </label>
        <label className="flex flex-col gap-1 text-label">
          {t('status')}
          <select
            name="status"
            defaultValue={status ?? ''}
            className="min-h-control-sm rounded-md border border-border-strong px-2"
          >
            <option value="">{t('anyStatus')}</option>
            <option value="ACTIVE">{t('statusValues.ACTIVE')}</option>
            <option value="DISABLED">{t('statusValues.DISABLED')}</option>
          </select>
        </label>
        <label className="flex flex-col gap-1 text-label">
          {t('role')}
          <select
            name="roleId"
            defaultValue={roleId ?? ''}
            className="min-h-control-sm rounded-md border border-border-strong px-2"
          >
            <option value="">{t('anyRole')}</option>
            {roles.ok
              ? roles.data.map((role) => (
                  <option key={role.id} value={role.id}>
                    {role.name}
                  </option>
                ))
              : null}
          </select>
        </label>
        <button
          type="submit"
          className="min-h-control-sm rounded-md border border-brand-primary px-3 text-button-sm text-brand-primary hover:bg-brand-primary-subtle"
        >
          {t('apply')}
        </button>
      </form>

      {list.data.items.length === 0 ? (
        <EmptyState title={t('empty')}>
          {q || status || roleId ? t('emptyFiltered') : null}
        </EmptyState>
      ) : (
        <div className="overflow-x-auto rounded-lg border border-border-default">
          <table className="w-full min-w-[40rem] text-start text-body">
            <caption className="sr-only">
              {t('tableCaption', { count: info.totalElements })}
            </caption>
            <thead className="bg-surface-sunken text-label text-text-secondary">
              <tr>
                <th scope="col" className="px-3 py-2 text-start">
                  {t('name')}
                </th>
                <th scope="col" className="px-3 py-2 text-start">
                  {t('roles')}
                </th>
                <th scope="col" className="px-3 py-2 text-start">
                  {t('status')}
                </th>
                <th scope="col" className="px-3 py-2 text-start">
                  {t('lastSignIn')}
                </th>
              </tr>
            </thead>
            <tbody>
              {list.data.items.map((staff) => (
                <tr key={staff.id} className="border-t border-border-default">
                  <td className="px-3 py-2">
                    <Link href={`/staff/${staff.id}`} className="text-text-link underline">
                      {staff.fullName}
                    </Link>
                    <span className="block text-small text-text-muted">{staff.email}</span>
                  </td>
                  <td className="px-3 py-2 text-small">
                    {staff.roles.map((r) => r.name).join(', ') || t('noRoles')}
                  </td>
                  <td className="px-3 py-2">
                    <span className="flex flex-wrap gap-1">
                      <Badge tone={staff.status === 'ACTIVE' ? 'success' : 'neutral'}>
                        {t(`statusValues.${staff.status}`)}
                      </Badge>
                      {!staff.passwordSet ? (
                        <Badge tone="warning">{t('setupPending')}</Badge>
                      ) : null}
                    </span>
                  </td>
                  <td className="px-3 py-2 text-small">{formatDateTime(staff.lastSignInAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {info.totalPages > 1 ? (
        <Pagination
          label={t('pages')}
          status={t('pageStatus', { page: info.number + 1, total: info.totalPages })}
          previous={
            info.number > 0 ? { href: pageHref(info.number - 1), label: t('previous') } : undefined
          }
          next={
            info.number + 1 < info.totalPages
              ? { href: pageHref(info.number + 1), label: t('next') }
              : undefined
          }
          LinkComponent={Link}
        />
      ) : null}
    </div>
  );
}
