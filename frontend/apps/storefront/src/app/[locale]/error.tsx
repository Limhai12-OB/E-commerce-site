'use client';

import { Button } from '@commerce/ui';
import { useTranslations } from 'next-intl';
import { useEffect, useRef } from 'react';

export default function ErrorPage({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  const t = useTranslations('Error');
  const heading = useRef<HTMLHeadingElement>(null);

  useEffect(() => {
    heading.current?.focus();
  }, []);

  return (
    <div role="alert" className="flex max-w-reading flex-col gap-4 py-8">
      <h1 ref={heading} tabIndex={-1} className="text-heading-page">
        {t('title')}
      </h1>
      <p className="text-body text-text-secondary">{t('body')}</p>
      {error.digest ? (
        <p className="text-small text-text-muted">{t('reference', { digest: error.digest })}</p>
      ) : null}
      <div>
        <Button onClick={reset}>{t('retry')}</Button>
      </div>
    </div>
  );
}
