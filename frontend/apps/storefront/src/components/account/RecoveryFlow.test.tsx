import { act, fireEvent, screen } from '@testing-library/react';
import type { ComponentProps } from 'react';
import { afterEach, describe, expect, it, vi } from 'vitest';

import { renderWithLocale } from '../../test/render';

import { store } from '@/lib/api';

import { RecoveryFlow } from './RecoveryFlow';

vi.mock('@/i18n/navigation', () => ({
  Link: ({ href, children, ...props }: Omit<ComponentProps<'a'>, 'href'> & { href: string }) => (
    <a href={href} {...props}>
      {children}
    </a>
  ),
}));

vi.mock('@/lib/api', () => ({
  store: { requestRecovery: vi.fn(), completeRecovery: vi.fn() },
}));

const TOKEN = 'A'.repeat(43);

afterEach(() => {
  window.history.replaceState(null, '', '/en/account-recovery');
});

describe('account recovery link', () => {
  it('reads the token from the fragment and removes it from the address bar', () => {
    window.history.replaceState(null, '', `/en/account-recovery#token=${TOKEN}`);
    renderWithLocale(<RecoveryFlow />, 'en');
    expect(screen.getByRole('heading', { name: 'Choose a new password' })).toBeInTheDocument();
    expect(window.location.hash).toBe('');
  });

  it('also reads a link opened where the page is already shown (found by the end-to-end tests)', () => {
    renderWithLocale(<RecoveryFlow />, 'en');
    expect(screen.getByRole('heading', { name: 'Reset your password' })).toBeInTheDocument();

    act(() => {
      window.history.replaceState(null, '', `/en/account-recovery#token=${TOKEN}`);
      window.dispatchEvent(new HashChangeEvent('hashchange'));
    });
    expect(screen.getByRole('heading', { name: 'Choose a new password' })).toBeInTheDocument();
    expect(window.location.hash).toBe('');
  });

  it('shows a fresh form when the link is opened again after success', async () => {
    vi.mocked(store.completeRecovery).mockResolvedValue(undefined);
    window.history.replaceState(null, '', `/en/account-recovery#token=${TOKEN}`);
    renderWithLocale(<RecoveryFlow />, 'en');
    const sentence = 'a new sentence for this account';
    fireEvent.change(screen.getByLabelText('New password', { exact: true }), {
      target: { value: sentence },
    });
    fireEvent.change(screen.getByLabelText('Repeat the new password'), {
      target: { value: sentence },
    });
    await act(async () => {
      fireEvent.click(screen.getByRole('button', { name: 'Save new password' }));
    });
    expect(screen.getByRole('heading', { name: 'Password changed' })).toBeInTheDocument();

    act(() => {
      window.history.replaceState(null, '', `/en/account-recovery#token=${TOKEN}`);
      window.dispatchEvent(new HashChangeEvent('hashchange'));
    });
    expect(screen.getByRole('heading', { name: 'Choose a new password' })).toBeInTheDocument();
  });

  it('treats a malformed token as an invalid link', () => {
    window.history.replaceState(null, '', '/en/account-recovery#token=%E0%A4%A');
    renderWithLocale(<RecoveryFlow />, 'en');
    expect(screen.getByRole('heading', { name: 'Reset your password' })).toBeInTheDocument();
    expect(window.location.hash).toBe('');
  });
});
