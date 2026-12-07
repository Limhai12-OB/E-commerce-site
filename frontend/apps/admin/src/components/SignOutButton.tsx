'use client';

import { isApiError } from '@commerce/api-client';
import { Button } from '@commerce/ui';
import { useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useState } from 'react';

import { admin } from '@/lib/api';

/** Ends the staff session on the server, then leaves every dashboard page (nothing cached stays visible). */
export function SignOutButton() {
  const t = useTranslations('Shell');
  const router = useRouter();
  const [busy, setBusy] = useState(false);

  async function signOut() {
    setBusy(true);
    try {
      await admin.signOut();
    } catch (error) {
      if (!isApiError(error) || error.status !== 401) {
        setBusy(false);
        return;
      }
    }
    router.replace('/sign-in?notice=signed-out');
    router.refresh();
  }

  return (
    <Button
      variant="secondary"
      size="sm"
      onClick={signOut}
      loading={busy}
      loadingLabel={t('signingOut')}
    >
      {t('signOut')}
    </Button>
  );
}
