import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import axe from 'axe-core';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { navigationFor } from '@/lib/navigation';
import { renderWithLocale } from '@/test/render';

import { AdminShell } from './AdminShell';

const nav = vi.hoisted(() => ({ pathname: '/', replace: vi.fn(), refresh: vi.fn() }));
vi.mock('next/navigation', () => ({
  usePathname: () => nav.pathname,
  useRouter: () => ({ replace: nav.replace, refresh: nav.refresh, push: vi.fn() }),
}));
vi.mock('@/lib/api', () => ({
  ACTIVITY_EVENT: 'admin:activity',
  UNAUTHORIZED_EVENT: 'admin:unauthorized',
  admin: { signOut: vi.fn(async () => undefined), session: vi.fn() },
}));

function shell(permissions: string[], children: React.ReactNode = <h1>Dashboard overview</h1>) {
  return renderWithLocale(
    <AdminShell
      staff={{ fullName: 'Sokha Chan', email: 'sokha@example.test' }}
      items={navigationFor(permissions).map(({ key, href }) => ({ key, href }))}
      later={['orders', 'inventory']}
      idleTimeoutSeconds={900}
      absoluteExpiresAt={null}
    >
      {children}
    </AdminShell>,
  );
}

describe('admin shell', () => {
  beforeEach(() => {
    nav.pathname = '/';
    nav.replace.mockReset();
  });

  it('shows the signed-in staff member, sign-out, and the content; no development placeholder', () => {
    shell(['AUDIT_VIEW']);
    const banner = screen.getByRole('banner');
    expect(banner).toHaveTextContent('Sokha Chan');
    expect(within(banner).getByRole('button', { name: 'Sign out' })).toBeInTheDocument();
    expect(screen.getByRole('main')).toContainElement(
      screen.getByRole('heading', { name: 'Dashboard overview' }),
    );
    expect(screen.queryByText(/not available yet and no business data/)).not.toBeInTheDocument();
  });

  it('shows only the pages the permissions allow', () => {
    shell(['AUDIT_VIEW']);
    const sidebar = screen.getByRole('navigation', { name: 'Dashboard' });
    expect(
      within(sidebar)
        .getAllByRole('link')
        .map((l) => l.textContent),
    ).toEqual(['Overview', 'Audit log']);
  });

  it('shows the administration pages to a staff manager, with roles distinct from staff', () => {
    nav.pathname = '/staff/roles/1';
    shell(['STAFF_MANAGE', 'SETTINGS_MANAGE']);
    const sidebar = screen.getByRole('navigation', { name: 'Dashboard' });
    const links = within(sidebar).getAllByRole('link');
    expect(links.map((l) => l.textContent)).toEqual([
      'Overview',
      'Approvals',
      'Staff accounts',
      'Roles and permissions',
      'Business settings',
    ]);
    expect(within(sidebar).getByRole('link', { name: 'Roles and permissions' })).toHaveAttribute(
      'aria-current',
      'page',
    );
    expect(within(sidebar).getByRole('link', { name: 'Staff accounts' })).not.toHaveAttribute(
      'aria-current',
    );
  });

  it('lists the areas of later milestones as text, not links', () => {
    shell([]);
    const sidebar = screen.getByRole('navigation', { name: 'Dashboard' });
    expect(sidebar).toHaveTextContent('Orders, Inventory');
    expect(within(sidebar).queryByRole('link', { name: 'Orders' })).not.toBeInTheDocument();
  });

  it('opens the mobile navigation as a modal drawer and closes it with the close button, returning focus', async () => {
    const user = userEvent.setup();
    shell(['AUDIT_VIEW']);
    const menu = screen.getByRole('button', { name: 'Open navigation' });
    expect(menu).toHaveAttribute('aria-expanded', 'false');
    expect(screen.getAllByRole('navigation', { name: 'Dashboard' })).toHaveLength(1);

    await user.click(menu);
    expect(menu).toHaveAttribute('aria-expanded', 'true');
    const drawer = screen.getByRole('dialog', { name: 'Dashboard' });
    expect(within(drawer).getByRole('link', { name: 'Audit log' })).toBeInTheDocument();

    await user.click(within(drawer).getByRole('button', { name: 'Close navigation' }));
    expect(menu).toHaveAttribute('aria-expanded', 'false');
    expect(within(drawer).queryByRole('link')).not.toBeInTheDocument();
    expect(menu).toHaveFocus();
  });

  it('closes the drawer when a page is chosen (route change)', async () => {
    const user = userEvent.setup();
    const view = shell(['AUDIT_VIEW']);
    await user.click(screen.getByRole('button', { name: 'Open navigation' }));
    nav.pathname = '/audit';
    view.rerender(
      <AdminShell
        staff={{ fullName: 'Sokha Chan', email: 'sokha@example.test' }}
        items={[{ key: 'overview', href: '/' }]}
        later={[]}
        idleTimeoutSeconds={900}
        absoluteExpiresAt={null}
      >
        x
      </AdminShell>,
    );
    expect(screen.getByRole('button', { name: 'Open navigation' })).toHaveAttribute(
      'aria-expanded',
      'false',
    );
  });

  it('has no detectable accessibility violations', async () => {
    const { container } = shell(['STAFF_MANAGE', 'AUDIT_VIEW']);
    const results = await axe.run(container, { rules: { region: { enabled: false } } });
    expect(results.violations.map((v) => v.id)).toEqual([]);
  });
});
