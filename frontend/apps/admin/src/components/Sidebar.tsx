'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useTranslations } from 'next-intl';

import { navigationGroups } from './navigation';

export function Sidebar({ id }: { id: string }) {
  const t = useTranslations('Shell');
  const pathname = usePathname();

  return (
    <nav id={id} aria-label={t('navigationLabel')} className="flex flex-col gap-1 p-3">
      <ul className="flex flex-col gap-1">
        {navigationGroups.map((group) => {
          const label = t(`groups.${group.key}`);
          if (!group.available) {
            return (
              <li key={group.key}>
                <span
                  aria-disabled="true"
                  className="flex min-h-control-sm flex-col justify-center rounded-md px-3 py-1 text-label text-text-disabled"
                >
                  {label}
                  <span className="text-caption">{t('notAvailable')}</span>
                </span>
              </li>
            );
          }
          const current = pathname === group.href;
          return (
            <li key={group.key}>
              <Link
                href={group.href}
                aria-current={current ? 'page' : undefined}
                className={
                  'flex min-h-control-sm items-center rounded-md px-3 py-1 text-label ' +
                  (current
                    ? 'bg-brand-primary-subtle text-brand-primary'
                    : 'text-text-secondary hover:bg-surface-sunken hover:text-text-primary')
                }
              >
                {label}
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
