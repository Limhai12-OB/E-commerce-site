'use client';

import { isApiError, type CustomerAccount } from '@commerce/api-client';
import { Alert, Button, PasswordInput, Select, TextInput } from '@commerce/ui';
import { useFormatter, useTranslations } from 'next-intl';
import { useState, type FormEvent } from 'react';

import { useRouter } from '@/i18n/navigation';
import { store } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';

import { FormProblem } from './FormMessage';

/**
 * SCR-S-013 Account overview and profile (FR-ACC-003). Shows only what the account holds: no order history or
 * statistics exist before ordering opens. A request refused because the session ended sends the customer to sign in
 * again; the page is server-rendered on every visit, so nothing stale remains after signing out.
 */
export function AccountView({
  initial,
  initialEtag,
}: {
  initial: CustomerAccount;
  initialEtag: string;
}) {
  const t = useTranslations('Account');
  const auth = useTranslations('Auth');
  const format = useFormatter();
  const router = useRouter();
  const [account, setAccount] = useState(initial);
  const [etag, setEtag] = useState(initialEtag);
  const [editing, setEditing] = useState(false);
  const [notice, setNotice] = useState<'saved' | 'changed' | null>(null);
  const [signingOut, setSigningOut] = useState(false);

  function expired(error: unknown): boolean {
    if (isApiError(error) && error.status === 401) {
      router.replace({ pathname: '/sign-in', query: { next: '/account', notice: 'expired' } });
      return true;
    }
    return false;
  }

  async function signOut() {
    setSigningOut(true);
    try {
      await store.signOut();
    } catch (error) {
      // Already signed out is fine; anything else is shown by the sign-in page as a fresh start.
      if (!isApiError(error) || error.status !== 401) {
        setSigningOut(false);
        return;
      }
    }
    router.replace({ pathname: '/sign-in', query: { notice: 'signed-out' } });
    router.refresh();
  }

  return (
    <div className="flex max-w-reading flex-col gap-8">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <h1 className="text-heading-page">{t('title')}</h1>
        <Button
          variant="secondary"
          onClick={signOut}
          loading={signingOut}
          loadingLabel={t('signingOut')}
        >
          {t('signOut')}
        </Button>
      </div>

      <section aria-labelledby="details-title" className="flex flex-col gap-4">
        <h2 id="details-title" className="text-heading-section">
          {t('details')}
        </h2>
        {notice ? (
          <Alert tone={notice === 'saved' ? 'success' : 'warning'}>{t(notice)}</Alert>
        ) : null}
        {editing ? (
          <ProfileForm
            account={account}
            etag={etag}
            onCancel={() => setEditing(false)}
            onSaved={(next, nextEtag) => {
              setAccount(next);
              setEtag(nextEtag);
              setEditing(false);
              setNotice('saved');
              router.refresh();
            }}
            onConflict={() => {
              setEditing(false);
              setNotice('changed');
              router.refresh();
            }}
            onExpired={expired}
          />
        ) : (
          <>
            <dl className="grid grid-cols-1 gap-x-6 gap-y-3 sm:grid-cols-[max-content_1fr]">
              <Detail label={auth('fullName')} value={account.fullName} />
              <Detail label={auth('email')} value={account.email} />
              <Detail label={auth('phone')} value={account.phone ?? t('phoneNone')} />
              <Detail
                label={t('language')}
                value={account.preferredLocale === 'km' ? t('languageKm') : t('languageEn')}
              />
            </dl>
            <p className="text-small text-text-muted">
              {t('memberSince', {
                date: format.dateTime(new Date(account.createdAt), { dateStyle: 'long' }),
              })}
            </p>
            <Button
              variant="secondary"
              className="self-start"
              onClick={() => {
                setNotice(null);
                setEditing(true);
              }}
            >
              {t('edit')}
            </Button>
          </>
        )}
      </section>

      <PasswordSection onExpired={expired} />

      <p className="text-small text-text-muted">{t('later')}</p>
    </div>
  );
}

function Detail({ label, value }: { label: string; value: string }) {
  return (
    <div className="contents">
      <dt className="text-label text-text-secondary">{label}</dt>
      <dd className="text-body text-text-primary">{value}</dd>
    </div>
  );
}

function ProfileForm({
  account,
  etag,
  onCancel,
  onSaved,
  onConflict,
  onExpired,
}: {
  account: CustomerAccount;
  etag: string;
  onCancel: () => void;
  onSaved: (account: CustomerAccount, etag: string) => void;
  onConflict: () => void;
  onExpired: (error: unknown) => boolean;
}) {
  const t = useTranslations('Account');
  const auth = useTranslations('Auth');
  const describe = useProblemText();
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);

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
      const response = await store.updateAccount(
        {
          fullName: String(form.get('fullName') ?? '').trim(),
          phone: phone === '' ? null : phone,
          preferredLocale: form.get('preferredLocale') === 'en' ? 'en' : 'km',
        },
        etag,
      );
      onSaved(response.data, response.etag ?? etag);
    } catch (error) {
      if (onExpired(error)) {
        return;
      }
      if (isApiError(error) && error.status === 412) {
        onConflict();
        return;
      }
      setProblem(describe(error));
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} className="flex max-w-form flex-col gap-4">
      <FormProblem problem={problem} />
      <TextInput
        label={auth('fullName')}
        name="fullName"
        autoComplete="name"
        required
        maxLength={200}
        defaultValue={account.fullName}
        error={problem?.fields['fullName']}
      />
      <TextInput
        label={auth('phone')}
        name="phone"
        type="tel"
        inputMode="tel"
        autoComplete="tel"
        maxLength={30}
        hint={auth('phoneHint')}
        defaultValue={account.phone ?? ''}
        error={problem?.fields['phone']}
      />
      <Select label={t('language')} name="preferredLocale" defaultValue={account.preferredLocale}>
        <option value="km" lang="km">
          {t('languageKm')}
        </option>
        <option value="en" lang="en">
          {t('languageEn')}
        </option>
      </Select>
      <div className="flex flex-wrap gap-2">
        <Button type="submit" loading={busy} loadingLabel={t('saving')}>
          {t('save')}
        </Button>
        <Button type="button" variant="secondary" onClick={onCancel} disabled={busy}>
          {t('cancel')}
        </Button>
      </div>
    </form>
  );
}

function PasswordSection({ onExpired }: { onExpired: (error: unknown) => boolean }) {
  const t = useTranslations('Account');
  const auth = useTranslations('Auth');
  const describe = useProblemText();
  const [busy, setBusy] = useState(false);
  const [done, setDone] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    setBusy(true);
    setProblem(null);
    setDone(false);
    try {
      await store.changePassword(
        String(form.get('currentPassword') ?? ''),
        String(form.get('newPassword') ?? ''),
      );
      formElement.reset();
      setDone(true);
    } catch (error) {
      if (!onExpired(error)) {
        setProblem(describe(error));
      }
    } finally {
      setBusy(false);
    }
  }

  return (
    <section aria-labelledby="password-title" className="flex flex-col gap-4">
      <h2 id="password-title" className="text-heading-section">
        {t('passwordTitle')}
      </h2>
      {done ? <Alert tone="success">{t('passwordDone')}</Alert> : null}
      <FormProblem problem={problem} />
      <form onSubmit={submit} className="flex max-w-form flex-col gap-4">
        <PasswordInput
          label={auth('currentPassword')}
          name="currentPassword"
          autoComplete="current-password"
          required
          showLabel={auth('showPassword')}
          hideLabel={auth('hidePassword')}
          error={problem?.fields['currentPassword']}
        />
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
        <Button
          type="submit"
          variant="secondary"
          loading={busy}
          loadingLabel={t('passwordSubmitting')}
          className="self-start"
        >
          {t('passwordSubmit')}
        </Button>
      </form>
    </section>
  );
}
