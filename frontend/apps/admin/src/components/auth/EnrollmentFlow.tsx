'use client';

import type { Enrollment } from '@commerce/api-client';
import { Alert, Button, TextInput } from '@commerce/ui';
import { useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useState, type FormEvent } from 'react';

import { ProblemAlert } from '@/components/ProblemAlert';
import { admin } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';
import { safeNextPath } from '@/lib/safe-next';

import { QrCode } from './QrCode';
import { RecoveryCodes } from './RecoveryCodes';

/**
 * Second-factor enrollment (Task 14 brief Section 11): the secret is created on the server, shown here once as a QR
 * code and as text, and becomes active only after a correct code. Recovery codes are then shown once; they are kept
 * only in this component's memory and are gone when the staff member continues.
 */
export function EnrollmentFlow({
  required,
  next,
}: {
  required: boolean;
  next: string | undefined;
}) {
  const t = useTranslations('Enrollment');
  const router = useRouter();
  const describe = useProblemText();
  const [enrollment, setEnrollment] = useState<Enrollment | null>(null);
  const [codes, setCodes] = useState<string[] | null>(null);
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);

  async function start() {
    setBusy(true);
    setProblem(null);
    try {
      setEnrollment(await admin.beginEnrollment());
    } catch (error) {
      setProblem(describe(error));
    } finally {
      setBusy(false);
    }
  }

  async function confirm(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }
    const formElement = event.currentTarget;
    const code = String(new FormData(formElement).get('code') ?? '').replace(/\s/g, '');
    setBusy(true);
    setProblem(null);
    try {
      const result = await admin.confirmEnrollment(code);
      setEnrollment(null);
      setCodes(result.recoveryCodes);
    } catch (error) {
      const text = describe(error);
      setProblem(text.code === 'NOT_VERIFIED' ? { ...text, message: t('wrongCode') } : text);
      formElement.reset();
    } finally {
      setBusy(false);
    }
  }

  if (codes) {
    return (
      <RecoveryCodes
        codes={codes}
        title={t('codesTitle')}
        onDone={() => {
          setCodes(null);
          router.replace(safeNextPath(next));
          router.refresh();
        }}
      />
    );
  }

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">
          {required ? t('requiredIntro') : t('intro')}
        </p>
      </div>
      <ProblemAlert problem={problem} />
      {enrollment ? (
        <>
          <ol className="flex list-decimal flex-col gap-2 ps-5 text-body">
            <li>{t('step1')}</li>
            <li>{t('step2')}</li>
            <li>{t('step3')}</li>
          </ol>
          <div className="flex flex-col items-start gap-3">
            <QrCode value={enrollment.otpauthUri} label={t('qrLabel')} />
            <details className="text-small">
              <summary className="cursor-pointer text-text-link underline">{t('manual')}</summary>
              <p className="mt-2">
                {t('manualHint', { digits: enrollment.digits, seconds: enrollment.periodSeconds })}
              </p>
              <p
                className="mt-1 font-mono text-body tracking-wider break-all"
                data-testid="totp-secret"
              >
                {enrollment.secret.replace(/(.{4})/g, '$1 ').trim()}
              </p>
            </details>
          </div>
          <form onSubmit={confirm} className="flex flex-col gap-4">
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
            <Button
              type="submit"
              loading={busy}
              loadingLabel={t('confirming')}
              className="self-start"
            >
              {t('confirm')}
            </Button>
          </form>
          <Alert tone="info" live="none">
            {t('expires')}
          </Alert>
        </>
      ) : (
        <Button onClick={start} loading={busy} loadingLabel={t('starting')} className="self-start">
          {t('start')}
        </Button>
      )}
    </div>
  );
}
