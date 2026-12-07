import { act, screen } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { renderWithLocale } from '@/test/render';

import { SessionWatch } from './SessionWatch';

const router = vi.hoisted(() => ({ replace: vi.fn(), refresh: vi.fn() }));
vi.mock('next/navigation', () => ({ useRouter: () => router, usePathname: () => '/audit' }));
const api = vi.hoisted(() => ({ session: vi.fn(), signOut: vi.fn() }));
vi.mock('@/lib/api', () => ({
  ACTIVITY_EVENT: 'admin:activity',
  UNAUTHORIZED_EVENT: 'admin:unauthorized',
  admin: api,
}));

beforeEach(() => {
  vi.useFakeTimers();
  vi.clearAllMocks();
  window.history.replaceState(null, '', '/admin/audit?outcome=DENIED');
});
afterEach(() => vi.useRealTimers());

describe('session expiration', () => {
  it('warns two minutes before the idle limit', async () => {
    renderWithLocale(<SessionWatch idleTimeoutSeconds={900} absoluteExpiresAt={null} />);
    await act(async () => vi.advanceTimersByTime(12 * 60 * 1000));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    await act(async () => vi.advanceTimersByTime(2 * 60 * 1000));
    expect(
      screen.getByRole('dialog', { name: 'Your session is about to end' }),
    ).toBeInTheDocument();
  });

  it('counts API activity and postpones the warning', async () => {
    renderWithLocale(<SessionWatch idleTimeoutSeconds={900} absoluteExpiresAt={null} />);
    await act(async () => vi.advanceTimersByTime(12 * 60 * 1000));
    act(() => {
      window.dispatchEvent(new Event('admin:activity'));
    });
    await act(async () => vi.advanceTimersByTime(5 * 60 * 1000));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('goes to sign-in, keeping the page, when the backend reports the session as ended', () => {
    renderWithLocale(<SessionWatch idleTimeoutSeconds={900} absoluteExpiresAt={null} />);
    act(() => {
      window.dispatchEvent(new Event('admin:unauthorized'));
    });
    expect(router.replace).toHaveBeenCalledWith(
      '/sign-in?notice=expired&next=%2Faudit%3Foutcome%3DDENIED',
    );
  });

  it('ends at the absolute limit even with activity', async () => {
    const soon = new Date(Date.now() + 20_000).toISOString();
    renderWithLocale(<SessionWatch idleTimeoutSeconds={900} absoluteExpiresAt={soon} />);
    await act(async () => vi.advanceTimersByTime(25_000));
    expect(router.replace).toHaveBeenCalledWith(expect.stringContaining('/sign-in?notice=expired'));
  });
});
