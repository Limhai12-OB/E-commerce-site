'use client';

import { Alert, Button, PasswordInput, TextInput } from '@commerce/ui';
import { useTranslations } from 'next-intl';
import { useState, type FormEvent } from 'react';

import { Link, useRouter } from '@/i18n/navigation';
import { store } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';
import { safeNextPath } from '@/lib/safe-next';

import { FormProblem } from './FormMessage';

const NOTICES = {
  expired: 'expired',
  'signed-out': 'signedOut',
  'password-changed': 'passwordChanged',
} as const;

/** SCR-S-010 Sign in (FR-ACC-002). The password stays in the field; nothing is stored in the browser. */
export function SignInForm({
  next,
  notice,
}: {
  next: string | undefined;
  notice: string | undefined;
}) {
  const t = useTranslations('SignIn');
  const auth = useTranslations('Auth');
  const router = useRouter();
  const describe = useProblemText();
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);
  const noticeKey =
    notice && notice in NOTICES ? NOTICES[notice as keyof typeof NOTICES] : undefined;

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }
    const form = new FormData(event.currentTarget);
    setBusy(true);
    setProblem(null);
    try {
      await store.signIn(
        String(form.get('email') ?? '').trim(),
        String(form.get('password') ?? ''),
      );
      router.replace(safeNextPath(next));
      router.refresh();
    } catch (error) {
      setProblem(describe(error));
      setBusy(false);
    }
  }

  return (
    <div className="flex max-w-form flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('intro')}</p>
      </div>
      {noticeKey ? (
        <Alert tone={noticeKey === 'expired' ? 'warning' : 'success'} live="none">
          {t(noticeKey)}
        </Alert>
      ) : null}
      <FormProblem problem={problem} />
      <form onSubmit={submit} className="flex flex-col gap-4" noValidate={false}>
        <TextInput
          label={auth('email')}
          name="email"
          type="email"
          autoComplete="username"
          inputMode="email"
          required
          maxLength={254}
          error={problem?.fields['email']}
        />
        <PasswordInput
          label={auth('password')}
          name="password"
          autoComplete="current-password"
          required
          showLabel={auth('showPassword')}
          hideLabel={auth('hidePassword')}
          error={problem?.fields['password']}
        />
        <Button type="submit" loading={busy} loadingLabel={t('submitting')} className="self-start">
          {t('submit')}
        </Button>
      </form>
      <div className="flex flex-col gap-2 text-body">
        <Link href="/account-recovery" className="text-text-link underline">
          {t('forgot')}
        </Link>
        <p>
          {t('noAccount')}{' '}
          <Link href="/register" className="text-text-link underline">
            {t('register')}
          </Link>
        </p>
      </div>
    </div>
  );
}
