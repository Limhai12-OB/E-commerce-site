import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import axe from 'axe-core';
import { describe, expect, it, vi } from 'vitest';

import { renderWithLocale } from '@/test/render';

import { AdminShell } from './AdminShell';

vi.mock('next/navigation', () => ({ usePathname: () => '/' }));

describe('admin shell', () => {
  it('renders the top bar, development marker, sidebar, and content', () => {
    renderWithLocale(
      <AdminShell>
        <h1>Dashboard overview</h1>
      </AdminShell>,
    );
    expect(screen.getByRole('banner')).toHaveTextContent('Administration');
    expect(screen.getByRole('banner')).toHaveTextContent('Development');
    expect(screen.getByText(/Staff sign-in is not available yet/)).toBeInTheDocument();
    expect(screen.getByRole('main')).toContainElement(
      screen.getByRole('heading', { name: 'Dashboard overview' }),
    );
  });

  it('lists the Release 1 navigation groups in order, without Finance', () => {
    renderWithLocale(<AdminShell>content</AdminShell>);
    const nav = screen.getByRole('navigation', { name: 'Dashboard' });
    const items = within(nav)
      .getAllByRole('listitem')
      .map((item) => item.firstChild?.firstChild?.textContent);
    expect(items).toEqual([
      'Overview',
      'Orders',
      'Fulfillment',
      'Inventory',
      'Catalog',
      'Customers',
      'Approvals',
      'Reports',
      'Administration',
    ]);
    expect(within(nav).queryByText('Finance')).toBeNull();
  });

  it('links only to pages that exist and marks the current page', () => {
    renderWithLocale(<AdminShell>content</AdminShell>);
    const nav = screen.getByRole('navigation', { name: 'Dashboard' });
    const links = within(nav).getAllByRole('link');
    expect(links).toHaveLength(1);
    expect(links[0]).toHaveAccessibleName('Overview');
    expect(links[0]).toHaveAttribute('aria-current', 'page');
    expect(within(nav).getAllByText('Not available yet')).toHaveLength(8);
  });

  it('has no sign-in form or account menu (no fake login)', () => {
    renderWithLocale(<AdminShell>content</AdminShell>);
    expect(screen.queryByLabelText(/password/i)).toBeNull();
    expect(screen.queryByRole('button', { name: /sign (in|out)/i })).toBeNull();
  });

  it('opens and closes the navigation from the menu button', async () => {
    const user = userEvent.setup();
    renderWithLocale(<AdminShell>content</AdminShell>);
    const toggle = screen.getByRole('button', { name: 'Navigation menu' });
    expect(toggle).toHaveAttribute('aria-expanded', 'false');
    expect(toggle).toHaveAttribute(
      'aria-controls',
      screen.getByRole('navigation', { name: 'Dashboard' }).id,
    );
    await user.click(toggle);
    expect(toggle).toHaveAttribute('aria-expanded', 'true');
    await user.click(toggle);
    expect(toggle).toHaveAttribute('aria-expanded', 'false');
  });

  it('has no detectable accessibility violations', async () => {
    const { container } = renderWithLocale(
      <AdminShell>
        <h1>Dashboard overview</h1>
      </AdminShell>,
    );
    const results = await axe.run(container);
    expect(results.violations).toEqual([]);
  });
});
