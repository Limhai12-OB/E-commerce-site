'use client';

import { Alert, Button, PasswordInput, TextInput } from '@commerce/ui';
import { useLocale, useTranslations } from 'next-intl';
import { useRef, useState, type FormEvent } from 'react';

import { Link } from '@/i18n/navigation';
import { store } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';

import { FormProblem } from './FormMessage';

/**
 * SCR-S-011 Registration (FR-ACC-001). The answer is the same whether or not the address was registered before
 * (the backend emails the holder instead), so the page never reveals who has an account.
 */
export function RegisterForm() {
  const t = useTranslations('Register');
  const auth = useTranslations('Auth');
  const locale = useLocale() as 'km' | 'en';
  const describe = useProblemText();
  const [busy, setBusy] = useState(false);
  const [done, setDone] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);
  const doneRef = useRef<HTMLDivElement>(null);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }
    const form = new FormData(event.currentTarget);
    const phone = String(form.get('phone') ?? '').trim();
    setBusy(true);
    setProblem(null);
    try {
      await store.register({
        email: String(form.get('email') ?? '').trim(),
        fullName: String(form.get('fullName') ?? '').trim(),
        password: String(form.get('password') ?? ''),
        ...(phone ? { phone } : {}),
        preferredLocale: locale,
      });
      setDone(true);
      requestAnimationFrame(() => doneRef.current?.focus());
    } catch (error) {
      setProblem(describe(error));
    } finally {
      setBusy(false);
    }
  }

  if (done) {
    return (
      <div ref={doneRef} tabIndex={-1} className="flex max-w-form flex-col gap-4 outline-none">
        <h1 className="text-heading-page">{t('doneTitle')}</h1>
        <Alert tone="success">{t('done')}</Alert>
        <Link href="/sign-in" className="self-start text-text-link underline">
          {t('toSignIn')}
        </Link>
      </div>
    );
  }

  return (
    <div className="flex max-w-form flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">{t('intro')}</p>
      </div>
      <FormProblem problem={problem} />
      <form onSubmit={submit} className="flex flex-col gap-4">
        <TextInput
          label={auth('fullName')}
          name="fullName"
          autoComplete="name"
          required
          maxLength={200}
          error={problem?.fields['fullName']}
        />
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
        <TextInput
          label={auth('phone')}
          name="phone"
          type="tel"
          inputMode="tel"
          autoComplete="tel"
          maxLength={30}
          hint={auth('phoneHint')}
          error={problem?.fields['phone']}
        />
        <PasswordInput
          label={auth('password')}
          name="password"
          autoComplete="new-password"
          required
          minLength={15}
          hint={auth('passwordHint')}
          showLabel={auth('showPassword')}
          hideLabel={auth('hidePassword')}
          error={problem?.fields['password']}
        />
        <Button type="submit" loading={busy} loadingLabel={t('submitting')} className="self-start">
          {t('submit')}
        </Button>
      </form>
      <p className="text-body">
        {t('haveAccount')}{' '}
        <Link href="/sign-in" className="text-text-link underline">
          {t('toSignIn')}
        </Link>
      </p>
    </div>
  );
}
