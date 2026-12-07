'use client';

import type { SetupLink } from '@commerce/api-client';
import { Alert, Button } from '@commerce/ui';
import { useTranslations } from 'next-intl';
import { useState } from 'react';

import { formatDateTime } from '@/lib/format';

/** A credential setup link, shown once: it is not stored anywhere the dashboard can show it again. */
export function SetupLinkNotice({ link }: { link: SetupLink }) {
  const t = useTranslations('Staff');
  const [copied, setCopied] = useState(false);
  return (
    <Alert tone="warning" title={t('linkTitle')} live="none">
      <p>{t('linkBody', { expires: formatDateTime(link.expiresAt) })}</p>
      <p
        className="mt-2 rounded-md bg-surface-default p-2 font-mono text-small break-all"
        data-testid="setup-link"
      >
        {link.url}
      </p>
      <Button
        size="sm"
        variant="secondary"
        className="mt-2"
        onClick={async () => {
          await navigator.clipboard.writeText(link.url);
          setCopied(true);
        }}
      >
        {copied ? t('copied') : t('copyLink')}
      </Button>
    </Alert>
  );
}
