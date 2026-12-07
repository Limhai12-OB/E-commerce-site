import { act, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { ApiError } from '@commerce/api-client';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { renderWithLocale } from '@/test/render';

import { CredentialSetupForm } from './CredentialSetupForm';
import { EnrollmentFlow } from './EnrollmentFlow';
import { SecondFactorForm } from './SecondFactorForm';
import { SignInForm } from './SignInForm';

const router = vi.hoisted(() => ({ replace: vi.fn(), refresh: vi.fn(), push: vi.fn() }));
vi.mock('next/navigation', () => ({ useRouter: () => router, usePathname: () => '/sign-in' }));
const api = vi.hoisted(() => ({
  signIn: vi.fn(),
  verifySecondFactor: vi.fn(),
  beginEnrollment: vi.fn(),
  confirmEnrollment: vi.fn(),
  completeCredentialSetup: vi.fn(),
}));
vi.mock('@/lib/api', () => ({ admin: api }));

function problem(status: number, code: string) {
  return new ApiError(
    'problem',
    code,
    status,
    { type: 'about:blank', title: code, status, code },
    undefined,
  );
}

beforeEach(() => {
  vi.clearAllMocks();
});

describe('staff sign-in', () => {
  it('continues to the second-factor step, keeping a safe return path', async () => {
    api.signIn.mockResolvedValue({ authenticated: true, stage: 'SECOND_FACTOR' });
    const user = userEvent.setup();
    renderWithLocale(<SignInForm next="/audit" notice={undefined} />);
    await user.type(screen.getByLabelText('Email address'), 'staff@example.test');
    await user.type(screen.getByLabelText('Password'), 'correct horse battery staple');
    await user.click(screen.getByRole('button', { name: 'Sign in' }));
    expect(api.signIn).toHaveBeenCalledWith('staff@example.test', 'correct horse battery staple');
    expect(router.replace).toHaveBeenCalledWith('/sign-in/second-factor?next=%2Faudit');
  });

  it('sends a staff member who must enrol to enrollment, and drops an unsafe return path', async () => {
    api.signIn.mockResolvedValue({ authenticated: true, stage: 'ENROLLMENT' });
    const user = userEvent.setup();
    renderWithLocale(<SignInForm next="//evil.example" notice={undefined} />);
    await user.type(screen.getByLabelText('Email address'), 'a@example.test');
    await user.type(screen.getByLabelText('Password'), 'x');
    await user.click(screen.getByRole('button', { name: 'Sign in' }));
    expect(router.replace).toHaveBeenCalledWith('/second-factor-enrollment');
  });

  it('shows one generic message for wrong credentials', async () => {
    api.signIn.mockRejectedValue(problem(401, 'NOT_VERIFIED'));
    const user = userEvent.setup();
    renderWithLocale(<SignInForm next={undefined} notice={undefined} />);
    await user.type(screen.getByLabelText('Email address'), 'a@example.test');
    await user.type(screen.getByLabelText('Password'), 'x');
    await user.click(screen.getByRole('button', { name: 'Sign in' }));
    expect(await screen.findByRole('alert')).toHaveTextContent(
      'The email address or password is not correct.',
    );
    expect(router.replace).not.toHaveBeenCalled();
  });

  it('shows the session-expired notice', () => {
    renderWithLocale(<SignInForm next={undefined} notice="expired" />);
    expect(screen.getByText('Your session has ended. Please sign in again.')).toBeInTheDocument();
  });
});

describe('second factor', () => {
  it('switches between the app code and a recovery code', async () => {
    const user = userEvent.setup();
    renderWithLocale(<SecondFactorForm next={undefined} />);
    expect(screen.getByLabelText('Authentication code')).toHaveAttribute(
      'autocomplete',
      'one-time-code',
    );
    await user.click(screen.getByRole('button', { name: 'Use a recovery code instead' }));
    expect(screen.getByLabelText('Recovery code')).toBeInTheDocument();
  });

  it('clears the field and explains a wrong code', async () => {
    api.verifySecondFactor.mockRejectedValue(problem(401, 'NOT_VERIFIED'));
    const user = userEvent.setup();
    renderWithLocale(<SecondFactorForm next={undefined} />);
    await user.type(screen.getByLabelText('Authentication code'), '123456');
    await user.click(screen.getByRole('button', { name: 'Verify' }));
    expect(await screen.findByRole('alert')).toHaveTextContent(
      'This code is not correct or has already been used.',
    );
    expect(screen.getByLabelText('Authentication code')).toHaveValue('');
  });

  it('returns to sign-in when the sign-in window has expired', async () => {
    api.verifySecondFactor.mockRejectedValue(problem(401, 'SESSION_EXPIRED'));
    const user = userEvent.setup();
    renderWithLocale(<SecondFactorForm next={undefined} />);
    await user.type(screen.getByLabelText('Authentication code'), '123456');
    await user.click(screen.getByRole('button', { name: 'Verify' }));
    await waitFor(() => expect(router.replace).toHaveBeenCalledWith('/sign-in?notice=expired'));
  });
});

describe('second-factor enrollment', () => {
  it('draws the QR code locally, then shows recovery codes once and continues only after confirmation', async () => {
    api.beginEnrollment.mockResolvedValue({
      secret: 'JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP',
      otpauthUri:
        'otpauth://totp/Administration:staff%40example.test?secret=JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP&issuer=Administration',
      digits: 6,
      periodSeconds: 30,
    });
    api.confirmEnrollment.mockResolvedValue({
      recoveryCodes: ['AAAA-BBBB', 'CCCC-DDDD'],
      session: {},
    });
    const fetchSpy = vi.spyOn(globalThis, 'fetch');
    const user = userEvent.setup();
    renderWithLocale(<EnrollmentFlow required next={undefined} />);
    expect(screen.getByText(/you must set up two-step verification/)).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Start setup' }));

    const qr = await screen.findByRole('img', { name: 'QR code for your authenticator app' });
    expect(qr.tagName.toLowerCase()).toBe('svg');
    expect(qr.querySelector('path')?.getAttribute('d')?.length).toBeGreaterThan(100);
    expect(document.querySelector('img[src]')).toBeNull();
    expect(fetchSpy).not.toHaveBeenCalled();
    expect(screen.getByTestId('totp-secret')).toHaveTextContent('JBSW Y3DP');

    await user.type(screen.getByLabelText('Code from the app'), '123 456');
    await user.click(screen.getByRole('button', { name: 'Finish setup' }));
    expect(api.confirmEnrollment).toHaveBeenCalledWith('123456');
    expect(await screen.findByTestId('recovery-codes')).toHaveTextContent('AAAA-BBBB');
    expect(screen.queryByTestId('totp-secret')).not.toBeInTheDocument();

    const proceed = screen.getByRole('button', { name: 'Continue' });
    expect(proceed).toBeDisabled();
    await user.click(proceed);
    expect(router.replace).not.toHaveBeenCalled();
    await user.click(screen.getByLabelText('I have stored these codes somewhere safe.'));
    await user.click(screen.getByRole('button', { name: 'Continue' }));
    expect(router.replace).toHaveBeenCalledWith('/');
    fetchSpy.mockRestore();
  });
});

describe('credential setup', () => {
  it('reads the token from the fragment and removes it from the address bar', async () => {
    const token = 'A'.repeat(43);
    window.history.replaceState(null, '', `/admin/credential-setup#token=${token}`);
    api.completeCredentialSetup.mockResolvedValue(undefined);
    const user = userEvent.setup();
    renderWithLocale(<CredentialSetupForm />);
    await screen.findByLabelText('New password');
    expect(window.location.hash).toBe('');
    await user.type(screen.getByLabelText('New password'), 'a long and memorable sentence');
    await user.type(screen.getByLabelText('Repeat the password'), 'a long and memorable sentence');
    await user.click(screen.getByRole('button', { name: 'Set password' }));
    expect(api.completeCredentialSetup).toHaveBeenCalledWith(
      token,
      'a long and memorable sentence',
    );
    expect(await screen.findByText('Your password is set.')).toBeInTheDocument();
  });

  it('explains an invalid link without a form', async () => {
    window.history.replaceState(null, '', '/admin/credential-setup');
    await act(async () => {
      renderWithLocale(<CredentialSetupForm />);
    });
    expect(screen.getByText(/This link is not valid or has expired/)).toBeInTheDocument();
    expect(screen.queryByLabelText('New password')).not.toBeInTheDocument();
  });
});
