'use client';

import Link from 'next/link';
import { useTranslations } from 'next-intl';

import { isActive, navigationItems, type NavigationItem } from '@/lib/navigation';

export interface SidebarItem {
  key: NavigationItem['key'];
  href: string;
}

/** The pages this staff member may use, then the Release 1 areas not built yet, as plain text. */
export function Sidebar({
  id,
  items,
  later,
  pathname,
}: {
  id: string;
  items: SidebarItem[];
  later: string[];
  pathname: string;
}) {
  const t = useTranslations('Shell');
  const full = items
    .map((item) => navigationItems.find((n) => n.key === item.key))
    .filter((item): item is NavigationItem => Boolean(item));
  return (
    <nav id={id} aria-label={t('navigationLabel')} className="flex flex-col gap-4 p-3">
      <ul className="flex flex-col gap-1">
        {full.map((item) => {
          const current = isActive(item, pathname, full);
          return (
            <li key={item.key}>
              <Link
                href={item.href}
                aria-current={current ? 'page' : undefined}
                className={
                  'flex min-h-control-sm items-center rounded-md px-3 py-1 text-label ' +
                  (current
                    ? 'bg-brand-primary-subtle text-brand-primary'
                    : 'text-text-secondary hover:bg-surface-sunken hover:text-text-primary')
                }
              >
                {t(`pages.${item.key}`)}
              </Link>
            </li>
          );
        })}
      </ul>
      {later.length > 0 ? (
        <div className="flex flex-col gap-1 px-3">
          <p className="text-caption text-text-muted">{t('notAvailable')}</p>
          <p className="text-small text-text-muted">
            {later.map((key) => t(`groups.${key as 'orders'}`)).join(', ')}
          </p>
        </div>
      ) : null}
    </nav>
  );
}
