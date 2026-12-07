'use client';

import { usePathname } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useEffect, useRef, useState, type ReactNode } from 'react';

import Link from 'next/link';

import { SessionWatch } from './SessionWatch';
import { Sidebar, type SidebarItem } from './Sidebar';
import { SignOutButton } from './SignOutButton';

export interface AdminShellProps {
  staff: { fullName: string; email: string };
  items: SidebarItem[];
  later: string[];
  idleTimeoutSeconds: number;
  absoluteExpiresAt: string | null;
  children: ReactNode;
}

/**
 * Dashboard application shell (INFORMATION_ARCHITECTURE.md Section 5; Task 14 finding F-06). From the large breakpoint
 * the sidebar is always shown. Below it, the menu button opens the same navigation in a modal drawer (native
 * `<dialog>`): focus moves into it, Tab stays inside, Escape or the close button or choosing a page closes it, and
 * focus returns to the menu button. The closed drawer and the hidden desktop sidebar are not rendered as
 * focusable content.
 */
export function AdminShell({
  staff,
  items,
  later,
  idleTimeoutSeconds,
  absoluteExpiresAt,
  children,
}: AdminShellProps) {
  const t = useTranslations('Shell');
  const pathname = usePathname();
  const drawer = useRef<HTMLDialogElement>(null);
  const menuButton = useRef<HTMLButtonElement>(null);
  const [open, setOpen] = useState(false);

  useEffect(() => {
    const dialog = drawer.current;
    if (!dialog) {
      return;
    }
    if (open && !dialog.open) {
      if (typeof dialog.showModal === 'function') {
        dialog.showModal();
      } else {
        dialog.setAttribute('open', '');
      }
    } else if (!open && dialog.open) {
      if (typeof dialog.close === 'function') {
        dialog.close();
      } else {
        dialog.removeAttribute('open');
      }
      menuButton.current?.focus();
    }
  }, [open]);

  // Choosing a page in the drawer closes it.
  const [shownPath, setShownPath] = useState(pathname);
  if (shownPath !== pathname) {
    setShownPath(pathname);
    setOpen(false);
  }

  return (
    <div className="flex min-h-dvh flex-col">
      <a
        href="#main"
        className="sr-only focus:not-sr-only focus:absolute focus:start-4 focus:top-2 focus:z-(--z-toast) focus:rounded-md focus:bg-surface-default focus:px-4 focus:py-2 focus:shadow-md"
      >
        {t('skipToContent')}
      </a>
      <header className="sticky top-0 z-(--z-header) flex min-h-header-admin flex-wrap items-center gap-3 border-b border-border-default bg-surface-default px-4">
        <button
          ref={menuButton}
          type="button"
          aria-haspopup="dialog"
          aria-expanded={open}
          onClick={() => setOpen(true)}
          className="inline-flex size-touch-min items-center justify-center rounded-md text-text-secondary hover:bg-surface-sunken lg:hidden"
        >
          <svg aria-hidden="true" viewBox="0 0 24 24" className="size-icon-lg" fill="currentColor">
            <path d="M3 6h18v2H3zm0 5h18v2H3zm0 5h18v2H3z" />
          </svg>
          <span className="sr-only">{t('openNavigation')}</span>
        </button>
        <p className="flex flex-wrap items-baseline gap-x-2">
          <span className="text-body-strong text-brand-secondary">{t('product')}</span>
          <span className="hidden text-small text-text-muted sm:inline">{t('identity')}</span>
        </p>
        <div className="ms-auto flex flex-wrap items-center gap-2">
          <Link
            href="/account"
            className="hidden min-h-control-sm flex-col justify-center rounded-md px-3 text-end hover:bg-surface-sunken sm:flex"
            aria-current={pathname === '/account' ? 'page' : undefined}
          >
            <span className="text-label text-text-primary">{staff.fullName}</span>
            <span className="text-caption text-text-muted">{staff.email}</span>
          </Link>
          <SignOutButton />
        </div>
      </header>
      <div className="flex flex-1">
        <aside className="hidden w-sidebar-expanded shrink-0 border-e border-border-default bg-surface-default lg:block">
          <Sidebar id="sidebar" items={items} later={later} pathname={pathname} />
        </aside>
        <main id="main" tabIndex={-1} className="min-w-0 flex-1 px-4 py-6 lg:px-8">
          <div className="mx-auto max-w-admin">{children}</div>
        </main>
      </div>

      {/* The backdrop click is a pointer convenience; keyboard users close the drawer with Escape or its close button. */}
      {/* eslint-disable-next-line jsx-a11y/click-events-have-key-events, jsx-a11y/no-noninteractive-element-interactions */}
      <dialog
        ref={drawer}
        aria-label={t('navigationLabel')}
        onCancel={(event) => {
          event.preventDefault();
          setOpen(false);
        }}
        onClick={(event) => {
          // A click on the backdrop (outside the panel) closes the drawer.
          if (event.target === event.currentTarget) {
            setOpen(false);
          }
        }}
        className="m-0 h-dvh max-h-dvh w-[min(20rem,85vw)] max-w-none border-e border-border-default bg-surface-default p-0 backdrop:bg-overlay-scrim lg:hidden"
      >
        {open ? (
          <div className="flex h-full flex-col">
            <div className="flex items-center justify-between border-b border-border-default px-3 py-2">
              <Link
                href="/account"
                className="flex flex-col rounded-md px-2 py-1 hover:bg-surface-sunken"
                onClick={() => setOpen(false)}
              >
                <span className="text-label">{staff.fullName}</span>
                <span className="text-caption text-text-muted">{staff.email}</span>
              </Link>
              <button
                type="button"
                onClick={() => setOpen(false)}
                className="inline-flex size-touch-min items-center justify-center rounded-md text-text-secondary hover:bg-surface-sunken"
              >
                <svg
                  aria-hidden="true"
                  viewBox="0 0 24 24"
                  className="size-icon-lg"
                  fill="currentColor"
                >
                  <path d="m6.4 5 5.6 5.6L17.6 5 19 6.4 13.4 12l5.6 5.6-1.4 1.4-5.6-5.6L6.4 19 5 17.6l5.6-5.6L5 6.4z" />
                </svg>
                <span className="sr-only">{t('closeNavigation')}</span>
              </button>
            </div>
            <Sidebar id="drawer-navigation" items={items} later={later} pathname={pathname} />
          </div>
        ) : null}
      </dialog>

      <SessionWatch idleTimeoutSeconds={idleTimeoutSeconds} absoluteExpiresAt={absoluteExpiresAt} />
    </div>
  );
}
