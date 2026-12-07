import type { AuditRecord, SettingView } from '@commerce/api-client';
import { Alert } from '@commerce/ui';
import type { Metadata } from 'next';
import Link from 'next/link';
import { notFound } from 'next/navigation';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { SettingEditor } from '@/components/settings/SettingEditor';
import { formatDateTime, humanize } from '@/lib/format';
import { hasAny } from '@/lib/navigation';
import { load, requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Settings'))('detailTitle') };
}

export default async function SettingPage({ params }: { params: Promise<{ key: string }> }) {
  const t = await getTranslations('Settings');
  const { me } = await requireStaff();
  if (!hasAny(me.permissions, 'SETTINGS_MANAGE')) {
    return <AccessDenied />;
  }
  const key = decodeURIComponent((await params).key);
  if (!/^[a-z]+(\.[a-z_]+)+$/.test(key)) {
    notFound();
  }
  const [setting, history] = await Promise.all([
    load<SettingView>(`/admin/settings/${encodeURIComponent(key)}`),
    load<AuditRecord[]>(`/admin/settings/${encodeURIComponent(key)}/history`),
  ]);
  if (!setting.ok) {
    return setting.status === 404 ? notFound() : <AccessDenied />;
  }
  const s = setting.data;
  const name = t.has(`names.${s.key}` as 'names.business.display_name')
    ? t(`names.${s.key}` as 'names.business.display_name')
    : s.key;
  return (
    <div className="flex max-w-admin-form flex-col gap-6">
      <div className="flex flex-col gap-2">
        <Link href="/settings" className="text-small text-text-link underline">
          {t('back')}
        </Link>
        <h1 className="text-heading-page">{name}</h1>
        <p className="text-body text-text-secondary">{s.description}</p>
        <p className="text-caption text-text-muted">
          <code>{s.key}</code>
          {s.requirement ? ` · ${s.requirement}` : ''}
        </p>
      </div>
      {s.editable ? (
        <SettingEditor setting={s} />
      ) : (
        <Alert tone="info" live="none" title={t('undecidedTitle')}>
          {t('undecidedBody', { dependency: s.dependency ?? '—' })}
        </Alert>
      )}
      <section aria-labelledby="history" className="flex flex-col gap-2">
        <h2 id="history" className="text-heading-section">
          {t('history')}
        </h2>
        {history.ok && history.data.length > 0 ? (
          <ul className="flex flex-col gap-1 text-small">
            {history.data.map((record) => (
              <li key={record.id}>
                {formatDateTime(record.occurredAt)} ·{' '}
                {record.actorName ?? humanize(record.actorType)} · {humanize(record.action)}
              </li>
            ))}
          </ul>
        ) : (
          <p className="text-small text-text-muted">{t('noHistory')}</p>
        )}
      </section>
    </div>
  );
}
