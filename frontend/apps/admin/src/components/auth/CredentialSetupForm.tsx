'use client';

import { Alert, Button, PasswordInput } from '@commerce/ui';
import Link from 'next/link';
import { useTranslations } from 'next-intl';
import { useEffect, useState, type FormEvent } from 'react';

import { ProblemAlert } from '@/components/ProblemAlert';
import { admin } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';

const TOKEN = /^[A-Za-z0-9_-]{43}$/;

/**
 * Staff credential setup (FR-STA-001): the link from an administrator carries a one-time token in the fragment,
 * which never reaches a server log or Referer header; it is removed from the address bar as soon as it is read.
 */
export function CredentialSetupForm() {
  const t = useTranslations('CredentialSetup');
  const describe = useProblemText();
  const [token, setToken] = useState<string | null | undefined>(undefined);
  const [busy, setBusy] = useState(false);
  const [done, setDone] = useState(false);
  const [mismatch, setMismatch] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);

  // Reads the fragment once after hydration (not available on the server) and removes it at once.
  useEffect(() => {
    const match = /(?:^|&)token=([^&]*)/.exec(window.location.hash.slice(1));
    window.history.replaceState(window.history.state, '', window.location.pathname);
    const value = match ? decodeURIComponent(match[1] ?? '') : '';
    // eslint-disable-next-line react-hooks/set-state-in-effect -- one-time read of browser-only state (the URL fragment)
    setToken(TOKEN.test(value) ? value : null);
  }, []);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy || !token) {
      return;
    }
    const form = new FormData(event.currentTarget);
    const password = String(form.get('password') ?? '');
    if (password !== String(form.get('confirm') ?? '')) {
      setMismatch(true);
      return;
    }
    setMismatch(false);
    setBusy(true);
    setProblem(null);
    try {
      await admin.completeCredentialSetup(token, password);
      setDone(true);
    } catch (error) {
      const text = describe(error);
      if (text.code === 'NOT_VERIFIED') {
        setToken(null);
      } else {
        setProblem(text);
      }
    } finally {
      setBusy(false);
    }
  }

  if (token === undefined) {
    return null;
  }
  if (done) {
    return (
      <div className="flex flex-col gap-4">
        <h1 className="text-heading-page">{t('doneTitle')}</h1>
        <Alert tone="success">{t('done')}</Alert>
        <Link href="/sign-in?notice=password-set" className="self-start text-text-link underline">
          {t('toSignIn')}
        </Link>
      </div>
    );
  }
  if (token === null) {
    return (
      <div className="flex flex-col gap-4">
        <h1 className="text-heading-page">{t('title')}</h1>
        <Alert tone="warning">{t('invalid')}</Alert>
      </div>
    );
  }
  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('intro')}</p>
      </div>
      <ProblemAlert problem={problem} />
      <form onSubmit={submit} className="flex flex-col gap-4">
        <PasswordInput
          label={t('password')}
          name="password"
          autoComplete="new-password"
          required
          minLength={15}
          size="sm"
          hint={t('passwordHint')}
          showLabel={t('showPassword')}
          hideLabel={t('hidePassword')}
          error={problem?.fields['password']}
        />
        <PasswordInput
          label={t('confirm')}
          name="confirm"
          autoComplete="new-password"
          required
          size="sm"
          showLabel={t('showPassword')}
          hideLabel={t('hidePassword')}
          error={mismatch ? t('mismatch') : undefined}
        />
        <Button type="submit" loading={busy} loadingLabel={t('saving')} className="self-start">
          {t('save')}
        </Button>
      </form>
    </div>
  );
}
