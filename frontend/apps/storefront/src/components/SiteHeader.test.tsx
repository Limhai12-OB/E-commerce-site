import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import axe from 'axe-core';
import type { ComponentProps } from 'react';
import { afterEach, describe, expect, it, vi } from 'vitest';

import { renderWithLocale } from '@/test/render';

import { SiteFooter } from './SiteFooter';
import { SiteHeader } from './SiteHeader';

type Href = string | { pathname: string; query?: Record<string, string>; hash?: string };

function toPath(href: Href): string {
  if (typeof href === 'string') {
    return href;
  }
  const query = new URLSearchParams(href.query ?? {}).toString();
  return `${href.pathname}${query ? `?${query}` : ''}${href.hash ? `#${href.hash}` : ''}`;
}

vi.mock('@/i18n/navigation', () => ({
  usePathname: () => '/',
  Link: ({
    href,
    locale,
    children,
    ...props
  }: Omit<ComponentProps<'a'>, 'href'> & { href: Href; locale?: string }) => {
    const path = toPath(href);
    return (
      <a href={`/${locale ?? 'km'}${path === '/' ? '' : path}`} {...props}>
        {children}
      </a>
    );
  },
}));

// The header asks the backend whether a customer is signed in; here nobody is.
vi.mock('@/lib/api', () => ({
  store: { session: () => Promise.resolve({ authenticated: false, customer: null }) },
}));

afterEach(() => {
  document.cookie = 'NEXT_LOCALE=; Max-Age=0; Path=/';
});

describe('storefront header', () => {
  it('renders in Khmer by default with the identity placeholder and development marker', () => {
    renderWithLocale(<SiteHeader />);
    expect(screen.getByRole('banner')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'ឈ្មោះហាងនឹងបញ្ជាក់ពេលក្រោយ' })).toHaveAttribute(
      'href',
      '/km',
    );
    expect(screen.getByText('កំណែអភិវឌ្ឍន៍')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'រំលងទៅមាតិកាចម្បង' })).toHaveAttribute('href', '#main');
  });

  it('offers both languages, each named in its own script, with the current one marked', () => {
    renderWithLocale(<SiteHeader />);
    const switcher = screen.getByRole('navigation', { name: 'ភាសា' });
    const khmer = within(switcher).getByRole('link', { name: /ខ្មែរ/ });
    const english = within(switcher).getByRole('link', { name: 'English' });
    expect(khmer).toHaveAttribute('lang', 'km');
    expect(khmer).toHaveAttribute('aria-current', 'true');
    expect(khmer).toHaveTextContent('(ភាសាបច្ចុប្បន្ន)');
    expect(english).toHaveAttribute('lang', 'en');
    expect(english).toHaveAttribute('href', '/en');
    expect(english).not.toHaveAttribute('aria-current');
  });

  it('renders in English', () => {
    renderWithLocale(<SiteHeader />, 'en');
    expect(screen.getByRole('link', { name: 'Store name to be confirmed' })).toBeInTheDocument();
    expect(screen.getByRole('navigation', { name: 'Language' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /English/ })).toHaveAttribute('aria-current', 'true');
  });

  it('remembers the chosen language in a preference cookie', async () => {
    const user = userEvent.setup();
    renderWithLocale(<SiteHeader />);
    const english = screen.getByRole('link', { name: 'English' });
    english.addEventListener('click', (event) => event.preventDefault());
    await user.click(english);
    expect(document.cookie).toContain('NEXT_LOCALE=en');
  });

  it('renders a footer without invented business details', () => {
    renderWithLocale(<SiteFooter />, 'en');
    const footer = screen.getByRole('contentinfo');
    expect(footer).toHaveTextContent('appear here once they are configured');
    expect(within(footer).queryByRole('link', { name: /phone|email|address/i })).toBeNull();
  });

  it('has no detectable accessibility violations', async () => {
    const { container } = renderWithLocale(
      <>
        <SiteHeader />
        <main id="main" />
      </>,
    );
    const results = await axe.run(container, { rules: { region: { enabled: false } } });
    expect(results.violations).toEqual([]);
  });
});
