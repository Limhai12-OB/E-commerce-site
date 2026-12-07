'use client';

import { Button, TextInput } from '@commerce/ui';
import { useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useState, type FormEvent } from 'react';

import { ProblemAlert } from '@/components/ProblemAlert';
import { admin } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';
import { safeNextPath } from '@/lib/safe-next';

/**
 * SCR-A-001 second step (NFR-SEC-008): a 6-digit code from the authenticator app, or one recovery code. Until it
 * succeeds the session has no permission at all.
 */
export function SecondFactorForm({ next }: { next: string | undefined }) {
  const t = useTranslations('SecondFactor');
  const router = useRouter();
  const describe = useProblemText();
  const [busy, setBusy] = useState(false);
  const [useRecovery, setUseRecovery] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }
    const formElement = event.currentTarget;
    const code = String(new FormData(formElement).get('code') ?? '').trim();
    setBusy(true);
    setProblem(null);
    try {
      await admin.verifySecondFactor(code);
      router.replace(safeNextPath(next));
      router.refresh();
    } catch (error) {
      const text = describe(error);
      if (text.code === 'SESSION_EXPIRED' || text.code === 'UNAUTHENTICATED') {
        router.replace('/sign-in?notice=expired');
        return;
      }
      setProblem(text.code === 'NOT_VERIFIED' ? { ...text, message: t('wrongCode') } : text);
      formElement.reset();
      setBusy(false);
    }
  }

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">
          {useRecovery ? t('recoveryIntro') : t('intro')}
        </p>
      </div>
      <ProblemAlert problem={problem} />
      <form
        onSubmit={submit}
        className="flex flex-col gap-4"
        key={useRecovery ? 'recovery' : 'totp'}
      >
        {useRecovery ? (
          <TextInput
            label={t('recoveryLabel')}
            name="code"
            autoComplete="off"
            autoCapitalize="characters"
            spellCheck={false}
            required
            maxLength={20}
            size="sm"
          />
        ) : (
          <TextInput
            label={t('codeLabel')}
            name="code"
            inputMode="numeric"
            autoComplete="one-time-code"
            pattern="[0-9 ]{6,7}"
            required
            maxLength={7}
            size="sm"
          />
        )}
        <Button type="submit" loading={busy} loadingLabel={t('verifying')} className="self-start">
          {t('verify')}
        </Button>
      </form>
      <Button
        variant="tertiary"
        size="sm"
        className="self-start"
        onClick={() => {
          setProblem(null);
          setUseRecovery((v) => !v);
        }}
      >
        {useRecovery ? t('useApp') : t('useRecovery')}
      </Button>
    </div>
  );
}
