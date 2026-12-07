import type { SettingView } from '@commerce/api-client';
import { Badge } from '@commerce/ui';
import type { Metadata } from 'next';
import Link from 'next/link';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { formatDateTime } from '@/lib/format';
import { hasAny } from '@/lib/navigation';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Settings'))('title') };
}

/**
 * SCR-A-028 Business settings: only the settings defined in code, each with its own form; no free key-value editing.
 * Settings that depend on an open business decision are shown as such and cannot be changed.
 */
export default async function SettingsPage() {
  const t = await getTranslations('Settings');
  const { me } = await requireStaff();
  if (!hasAny(me.permissions, 'SETTINGS_MANAGE')) {
    return <AccessDenied />;
  }
  const result = await load<SettingView[]>('/admin/settings');
  if (!result.ok) {
    return <AccessDenied />;
  }
  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('intro')}</p>
      </div>
      <ul className="flex flex-col gap-3">
        {result.data.map((setting) => (
          <li
            key={setting.key}
            className="flex flex-col gap-1 rounded-lg border border-border-default bg-surface-default p-4"
          >
            <div className="flex flex-wrap items-center gap-2">
              <Link
                href={`/settings/${encodeURIComponent(setting.key)}`}
                className="text-body-strong text-text-link underline"
              >
                {t.has(`names.${setting.key}` as 'names.business.display_name')
                  ? t(`names.${setting.key}` as 'names.business.display_name')
                  : setting.key}
              </Link>
              <Badge
                tone={
                  setting.status === 'SET'
                    ? 'success'
                    : setting.status === 'UNDECIDED'
                      ? 'neutral'
                      : 'warning'
                }
              >
                {t(`status.${setting.status}`)}
              </Badge>
            </div>
            <p className="text-small text-text-secondary">{setting.description}</p>
            {setting.status === 'UNDECIDED' && setting.dependency ? (
              <p className="text-small text-text-muted">
                {t('dependsOn', { dependency: setting.dependency })}
              </p>
            ) : null}
            {setting.updatedAt ? (
              <p className="text-caption text-text-muted">
                {t('updated', {
                  name: setting.updatedBy?.name ?? '—',
                  date: formatDateTime(setting.updatedAt),
                })}
              </p>
            ) : null}
          </li>
        ))}
      </ul>
    </div>
  );
}
