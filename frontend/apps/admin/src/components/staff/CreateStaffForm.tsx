'use client';

import type { SetupLink } from '@commerce/api-client';
import { Alert, Button, TextInput } from '@commerce/ui';
import Link from 'next/link';
import { useTranslations } from 'next-intl';
import { useState, type FormEvent } from 'react';

import { ProblemAlert } from '@/components/ProblemAlert';
import { admin, newIdempotencyKey } from '@/lib/api';
import { useProblemText, type ProblemText } from '@/lib/problems';

import { SetupLinkNotice } from './SetupLinkNotice';

/**
 * Creates a staff account without any role (FR-STA-001): roles are requested afterwards and need approval. The
 * one-time setup link is shown once here, for the administrator to pass on through a trusted channel.
 */
export function CreateStaffForm() {
  const t = useTranslations('Staff');
  const describe = useProblemText();
  const [key] = useState(newIdempotencyKey);
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState<ProblemText | null>(null);
  const [created, setCreated] = useState<{
    id: string;
    name: string;
    link: SetupLink | undefined;
  } | null>(null);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) {
      return;
    }
    const form = new FormData(event.currentTarget);
    setBusy(true);
    setProblem(null);
    try {
      const result = await admin.createStaff(
        String(form.get('email') ?? '').trim(),
        String(form.get('fullName') ?? '').trim(),
        key,
      );
      setCreated({ id: result.staff.id, name: result.staff.fullName, link: result.setupLink });
    } catch (error) {
      setProblem(describe(error));
    } finally {
      setBusy(false);
    }
  }

  if (created) {
    return (
      <div className="flex max-w-admin-form flex-col gap-4">
        <h1 className="text-heading-page">{t('createdTitle')}</h1>
        <Alert tone="success">{t('created', { name: created.name })}</Alert>
        {created.link ? <SetupLinkNotice link={created.link} /> : null}
        <Link href={`/staff/${created.id}`} className="self-start text-text-link underline">
          {t('openCreated')}
        </Link>
      </div>
    );
  }
  return (
    <div className="flex max-w-admin-form flex-col gap-6">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('addTitle')}</h1>
        <p className="text-body text-text-secondary">{t('addIntro')}</p>
      </div>
      <ProblemAlert problem={problem} />
      <form onSubmit={submit} className="flex flex-col gap-4">
        <TextInput
          label={t('fullName')}
          name="fullName"
          required
          maxLength={200}
          autoComplete="off"
          size="sm"
          error={problem?.fields['fullName']}
        />
        <TextInput
          label={t('email')}
          name="email"
          type="email"
          required
          maxLength={254}
          autoComplete="off"
          size="sm"
          error={problem?.fields['email']}
        />
        <Button type="submit" loading={busy} loadingLabel={t('creating')} className="self-start">
          {t('create')}
        </Button>
      </form>
    </div>
  );
}
