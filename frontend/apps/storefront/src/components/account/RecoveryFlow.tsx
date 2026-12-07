'use client';

import { Alert, Button, PasswordInput, TextInput } from '@commerce/ui';
import { useTranslations } from 'next-intl';
import { useEffect, useState, type FormEvent } from 'react';

import { Link } from '@/i18n/navigation';
import { store } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';

import { FormProblem } from './FormMessage';

const TOKEN = /^[A-Za-z0-9_-]{43}$/;

/**
 * SCR-S-012 Account recovery (FR-ACC-004). The emailed link carries its token in the fragment (`#token=`), which
 * browsers never send to a server or in a Referer header; the page reads it once and removes it from the address
 * bar and history entry straight away.
 */
export function RecoveryFlow() {
  const [token, setToken] = useState<string | null>(null);
  // Counts the links read, so that a link opened again starts with a fresh form.
  const [reading, setReading] = useState(0);
  const [checked, setChecked] = useState(false);

  // Reads the fragment after hydration (it is not available on the server) and removes it at once. It is read again
  // when only the fragment changes, as when the link is opened in the tab where this page is already shown.
  useEffect(() => {
    const read = () => {
      const match = /(?:^|&)token=([^&]*)/.exec(window.location.hash.slice(1));
      if (match) {
        let value = '';
        try {
          value = decodeURIComponent(match[1] ?? '');
        } catch {
          // A malformed link is treated as invalid.
        }
        window.history.replaceState(
          window.history.state,
          '',
          window.location.pathname + window.location.search,
        );
        setToken(TOKEN.test(value) ? value : '');
        setReading((n) => n + 1);
      }
      setChecked(true);
    };
    read();
    window.addEventListener('hashchange', read);
    return () => window.removeEventListener('hashchange', read);
  }, []);

  if (!checked) {
    return null;
  }
  return token === null ? (
    <RequestForm invalidLink={false} />
  ) : token === '' ? (
    <RequestForm invalidLink />
  ) : (
    <ChooseForm key={reading} token={token} />
  );
}

function RequestForm({ invalidLink }: { invalidLink: boolean }) {
  const t = useTranslations('Recovery');
  const auth = useTranslations('Auth');
  const describe = useProblemText();
  const [busy, setBusy] = useState(false);
  const [sent, setSent] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);
  const [unavailable, setUnavailable] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }
    const email = String(new FormData(event.currentTarget).get('email') ?? '').trim();
    setBusy(true);
    setProblem(null);
    setUnavailable(false);
    try {
      await store.requestRecovery(email);
      setSent(true);
    } catch (error) {
      const text = describe(error);
      if (text.code === 'CHANNEL_NOT_CONFIGURED') {
        setUnavailable(true);
      } else {
        setProblem(text);
      }
    } finally {
      setBusy(false);
    }
  }

  if (sent) {
    return (
      <div className="flex max-w-form flex-col gap-4">
        <h1 className="text-heading-page">{t('sentTitle')}</h1>
        <Alert tone="success">{t('sent')}</Alert>
      </div>
    );
  }
  return (
    <div className="flex max-w-form flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('intro')}</p>
      </div>
      {invalidLink ? (
        <Alert tone="warning" live="none">
          {t('invalidLink')}
        </Alert>
      ) : null}
      {unavailable ? <Alert tone="warning">{t('unavailable')}</Alert> : null}
      <FormProblem problem={problem} />
      <form onSubmit={submit} className="flex flex-col gap-4">
        <TextInput
          label={auth('email')}
          name="email"
          type="email"
          inputMode="email"
          autoComplete="email"
          required
          maxLength={254}
          error={problem?.fields['email']}
        />
        <Button type="submit" loading={busy} loadingLabel={t('submitting')} className="self-start">
          {t('submit')}
        </Button>
      </form>
    </div>
  );
}

function ChooseForm({ token }: { token: string }) {
  const t = useTranslations('Recovery');
  const auth = useTranslations('Auth');
  const signIn = useTranslations('SignIn');
  const describe = useProblemText();
  const [busy, setBusy] = useState(false);
  const [done, setDone] = useState(false);
  const [invalid, setInvalid] = useState(false);
  const [mismatch, setMismatch] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }
    const form = new FormData(event.currentTarget);
    const password = String(form.get('newPassword') ?? '');
    if (password !== String(form.get('confirmPassword') ?? '')) {
      setMismatch(true);
      return;
    }
    setMismatch(false);
    setBusy(true);
    setProblem(null);
    try {
      await store.completeRecovery(token, password);
      setDone(true);
    } catch (error) {
      const text = describe(error);
      if (text.code === 'NOT_VERIFIED') {
        setInvalid(true);
      } else {
        setProblem(text);
      }
    } finally {
      setBusy(false);
    }
  }

  if (invalid) {
    return <RequestForm invalidLink />;
  }
  if (done) {
    return (
      <div className="flex max-w-form flex-col gap-4">
        <h1 className="text-heading-page">{t('doneTitle')}</h1>
        <Alert tone="success">{t('done')}</Alert>
        <Link
          href={{ pathname: '/sign-in', query: { notice: 'password-changed' } }}
          className="self-start text-text-link underline"
        >
          {signIn('title')}
        </Link>
      </div>
    );
  }
  return (
    <div className="flex max-w-form flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('chooseTitle')}</h1>
        <p className="text-body text-text-secondary">{t('chooseIntro')}</p>
      </div>
      <FormProblem problem={problem} />
      <form onSubmit={submit} className="flex flex-col gap-4">
        <PasswordInput
          label={auth('newPassword')}
          name="newPassword"
          autoComplete="new-password"
          required
          minLength={15}
          hint={auth('passwordHint')}
          showLabel={auth('showPassword')}
          hideLabel={auth('hidePassword')}
          error={problem?.fields['newPassword']}
        />
        <PasswordInput
          label={auth('confirmPassword')}
          name="confirmPassword"
          autoComplete="new-password"
          required
          showLabel={auth('showPassword')}
          hideLabel={auth('hidePassword')}
          error={mismatch ? t('mismatch') : undefined}
        />
        <Button
          type="submit"
          loading={busy}
          loadingLabel={t('chooseSubmitting')}
          className="self-start"
        >
          {t('chooseSubmit')}
        </Button>
      </form>
    </div>
  );
}
