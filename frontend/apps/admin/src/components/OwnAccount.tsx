'use client';

import { Alert, Button, PasswordInput, TextInput } from '@commerce/ui';
import { useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useState, type FormEvent } from 'react';

import { ProblemAlert } from '@/components/ProblemAlert';
import { RecoveryCodes } from '@/components/auth/RecoveryCodes';
import { admin } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';

export function OwnAccount({
  email,
  enrolled,
  remaining,
}: {
  email: string;
  enrolled: boolean;
  remaining: number;
}) {
  const t = useTranslations('Account');
  const router = useRouter();
  const describe = useProblemText();
  const [busy, setBusy] = useState<'password' | 'codes' | null>(null);
  const [problem, setProblem] = useState<{ where: 'password' | 'codes'; text: ProblemText } | null>(
    null,
  );
  const [mismatch, setMismatch] = useState(false);
  const [changed, setChanged] = useState(false);
  const [codes, setCodes] = useState<string[] | null>(null);

  async function changePassword(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    const next = String(form.get('newPassword') ?? '');
    if (next !== String(form.get('confirm') ?? '')) {
      setMismatch(true);
      return;
    }
    setMismatch(false);
    setBusy('password');
    setProblem(null);
    setChanged(false);
    try {
      await admin.changePassword(String(form.get('currentPassword') ?? ''), next);
      formElement.reset();
      setChanged(true);
    } catch (error) {
      setProblem({ where: 'password', text: describe(error) });
    } finally {
      setBusy(null);
    }
  }

  async function regenerate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const formElement = event.currentTarget;
    setBusy('codes');
    setProblem(null);
    try {
      const result = await admin.regenerateRecoveryCodes(
        String(new FormData(formElement).get('code') ?? '').replace(/\s/g, ''),
      );
      setCodes(result.recoveryCodes);
    } catch (error) {
      const text = describe(error);
      setProblem({
        where: 'codes',
        text: text.code === 'NOT_VERIFIED' ? { ...text, message: t('wrongCode') } : text,
      });
      formElement.reset();
    } finally {
      setBusy(null);
    }
  }

  if (codes) {
    return (
      <RecoveryCodes
        codes={codes}
        title={t('newCodesTitle')}
        onDone={() => {
          setCodes(null);
          router.refresh();
        }}
      />
    );
  }

  return (
    <>
      <section aria-labelledby="password-title" className="flex flex-col gap-4">
        <h2 id="password-title" className="text-heading-section">
          {t('passwordTitle')}
        </h2>
        {changed ? <Alert tone="success">{t('passwordChanged')}</Alert> : null}
        <ProblemAlert problem={problem?.where === 'password' ? problem.text : null} />
        <form onSubmit={changePassword} className="flex flex-col gap-4">
          <input
            type="text"
            name="username"
            autoComplete="username"
            value={email}
            readOnly
            hidden
          />
          <PasswordInput
            label={t('currentPassword')}
            name="currentPassword"
            autoComplete="current-password"
            required
            size="sm"
            showLabel={t('show')}
            hideLabel={t('hide')}
          />
          <PasswordInput
            label={t('newPassword')}
            name="newPassword"
            autoComplete="new-password"
            required
            minLength={15}
            size="sm"
            hint={t('passwordHint')}
            showLabel={t('show')}
            hideLabel={t('hide')}
            error={problem?.where === 'password' ? problem.text.fields['newPassword'] : undefined}
          />
          <PasswordInput
            label={t('confirmPassword')}
            name="confirm"
            autoComplete="new-password"
            required
            size="sm"
            showLabel={t('show')}
            hideLabel={t('hide')}
            error={mismatch ? t('mismatch') : undefined}
          />
          <Button
            type="submit"
            loading={busy === 'password'}
            loadingLabel={t('saving')}
            className="self-start"
          >
            {t('changePassword')}
          </Button>
        </form>
      </section>
      {enrolled ? (
        <section aria-labelledby="codes-title" className="flex flex-col gap-4">
          <h2 id="codes-title" className="text-heading-section">
            {t('codesTitle')}
          </h2>
          <p className="text-body text-text-secondary">
            {t('codesRemaining', { count: remaining })}
          </p>
          <ProblemAlert problem={problem?.where === 'codes' ? problem.text : null} />
          <form onSubmit={regenerate} className="flex flex-col gap-4">
            <TextInput
              label={t('codeLabel')}
              name="code"
              inputMode="numeric"
              autoComplete="one-time-code"
              pattern="[0-9 ]{6,7}"
              required
              maxLength={7}
              size="sm"
              hint={t('codesHint')}
            />
            <Button
              type="submit"
              variant="secondary"
              loading={busy === 'codes'}
              loadingLabel={t('saving')}
              className="self-start"
            >
              {t('regenerate')}
            </Button>
          </form>
        </section>
      ) : null}
    </>
  );
}
