'use client';

import { Alert, Button, PasswordInput, TextInput } from '@commerce/ui';
import { useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useState, type FormEvent } from 'react';

import { ProblemAlert } from '@/components/ProblemAlert';
import { admin } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';
import { safeNextPath } from '@/lib/safe-next';

const NOTICES = ['expired', 'signed-out', 'password-set', 'reset'] as const;

/** SCR-A-001 Staff sign-in, first step: email and password. The answer says which step comes next. */
export function SignInForm({
  next,
  notice,
}: {
  next: string | undefined;
  notice: string | undefined;
}) {
  const t = useTranslations('SignIn');
  const router = useRouter();
  const describe = useProblemText();
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);
  const shownNotice = NOTICES.find((n) => n === notice);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }
    const form = new FormData(event.currentTarget);
    setBusy(true);
    setProblem(null);
    try {
      const session = await admin.signIn(
        String(form.get('email') ?? '').trim(),
        String(form.get('password') ?? ''),
      );
      const target = safeNextPath(next);
      const query = target === '/' ? '' : `?next=${encodeURIComponent(target)}`;
      if (session.stage === 'SECOND_FACTOR') {
        router.replace(`/sign-in/second-factor${query}`);
      } else if (session.stage === 'ENROLLMENT') {
        router.replace(`/second-factor-enrollment${query}`);
      } else {
        router.replace(target);
      }
      router.refresh();
    } catch (error) {
      setProblem(describe(error));
      setBusy(false);
    }
  }

  return (
    <div className="flex flex-col gap-6">
      <h1 className="text-heading-page">{t('title')}</h1>
      {shownNotice ? (
        <Alert tone={shownNotice === 'expired' ? 'warning' : 'success'} live="none">
          {t(`notice.${shownNotice}`)}
        </Alert>
      ) : null}
      <ProblemAlert problem={problem} />
      <form onSubmit={submit} className="flex flex-col gap-4">
        <TextInput
          label={t('email')}
          name="email"
          type="email"
          autoComplete="username"
          required
          maxLength={254}
          size="sm"
        />
        <PasswordInput
          label={t('password')}
          name="password"
          autoComplete="current-password"
          required
          size="sm"
          showLabel={t('showPassword')}
          hideLabel={t('hidePassword')}
        />
        <Button type="submit" loading={busy} loadingLabel={t('submitting')} className="self-start">
          {t('submit')}
        </Button>
      </form>
      <p className="text-small text-text-secondary">{t('help')}</p>
    </div>
  );
}
