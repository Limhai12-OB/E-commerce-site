'use client';

import { useTranslations } from 'next-intl';
import { useId, useState, type ReactNode } from 'react';

import { Sidebar } from './Sidebar';

/**
 * Dashboard application shell: top bar, sidebar, and content area (INFORMATION_ARCHITECTURE.md Section 5). On narrow
 * screens the sidebar opens from the top bar's navigation button. Global search, alerts, approvals shortcut, and the
 * account menu need staff sign-in and arrive in later milestones.
 */
export function AdminShell({ children }: { children: ReactNode }) {
  const t = useTranslations('Shell');
  const sidebarId = useId();
  const [open, setOpen] = useState(false);

  return (
    <div className="flex min-h-dvh flex-col">
      <a
        href="#main"
        className="sr-only focus:not-sr-only focus:absolute focus:start-4 focus:top-2 focus:z-(--z-toast) focus:rounded-md focus:bg-surface-default focus:px-4 focus:py-2 focus:shadow-md"
      >
        {t('skipToContent')}
      </a>
      <header className="sticky top-0 z-(--z-header) flex min-h-header-admin items-center gap-3 border-b border-border-default bg-surface-default px-4">
        <button
          type="button"
          aria-expanded={open}
          aria-controls={sidebarId}
          onClick={() => setOpen((value) => !value)}
          className="inline-flex size-touch-min items-center justify-center rounded-md text-text-secondary hover:bg-surface-sunken lg:hidden"
        >
          <svg aria-hidden="true" viewBox="0 0 24 24" className="size-icon-lg" fill="currentColor">
            <path d="M3 6h18v2H3zm0 5h18v2H3zm0 5h18v2H3z" />
          </svg>
          <span className="sr-only">{t('toggleNavigation')}</span>
        </button>
        <p className="flex flex-wrap items-baseline gap-x-2">
          <span className="text-body-strong text-brand-secondary">{t('product')}</span>
          <span className="text-small text-text-muted">{t('identity')}</span>
        </p>
        <span className="ms-auto rounded-sm bg-status-warning-subtle px-2 text-label text-status-warning">
          {t('environment')}
        </span>
      </header>
      <p className="border-b border-status-warning bg-status-warning-subtle px-4 py-2 text-small text-status-warning">
        {t('environmentNotice')}
      </p>
      <div className="flex flex-1">
        <aside
          className={
            'w-sidebar-expanded shrink-0 border-e border-border-default bg-surface-default lg:block ' +
            (open ? 'block' : 'hidden')
          }
        >
          <Sidebar id={sidebarId} />
        </aside>
        <main id="main" tabIndex={-1} className="min-w-0 flex-1 px-4 py-6 lg:px-8">
          <div className="mx-auto max-w-admin">{children}</div>
        </main>
      </div>
    </div>
  );
}
