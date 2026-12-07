'use client';

import { Alert, Button } from '@commerce/ui';
import { useTranslations } from 'next-intl';
import { useId, useState } from 'react';

/** Recovery codes shown once, with an explicit confirmation that they were saved before leaving the page. */
export function RecoveryCodes({
  codes,
  title,
  onDone,
}: {
  codes: string[];
  title: string;
  onDone: () => void;
}) {
  const t = useTranslations('RecoveryCodes');
  const checkId = useId();
  const [saved, setSaved] = useState(false);
  const [copied, setCopied] = useState(false);

  return (
    <div className="flex flex-col gap-4">
      <h1 className="text-heading-page">{title}</h1>
      <Alert tone="warning" live="none">
        {t('warning')}
      </Alert>
      <ul
        aria-label={t('listLabel')}
        className="grid grid-cols-2 gap-2 rounded-md border border-border-default bg-surface-sunken p-4 font-mono text-body"
        data-testid="recovery-codes"
      >
        {codes.map((code) => (
          <li key={code}>{code}</li>
        ))}
      </ul>
      <Button
        variant="secondary"
        size="sm"
        className="self-start"
        onClick={async () => {
          await navigator.clipboard.writeText(codes.join('\n'));
          setCopied(true);
        }}
      >
        {copied ? t('copied') : t('copy')}
      </Button>
      <div className="flex items-start gap-2">
        <input
          id={checkId}
          type="checkbox"
          className="mt-1 size-5"
          checked={saved}
          onChange={(e) => setSaved(e.target.checked)}
        />
        <label htmlFor={checkId} className="text-body">
          {t('confirm')}
        </label>
      </div>
      <Button
        onClick={onDone}
        disabled={!saved}
        disabledReason={saved ? undefined : t('confirmFirst')}
        className="self-start"
      >
        {t('continue')}
      </Button>
    </div>
  );
}
