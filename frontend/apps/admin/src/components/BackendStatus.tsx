import { getTranslations } from 'next-intl/server';

import { readBackendReadiness } from '@/lib/backend';

/** Shows whether the backend readiness probe answers, read on the server through the internal URL. */
export async function BackendStatus() {
  const [t, readiness] = await Promise.all([getTranslations('Overview'), readBackendReadiness()]);
  const ready = readiness === 'ready';
  return (
    <p
      data-testid="backend-status"
      data-state={readiness}
      className={
        'rounded-md border px-4 py-3 text-body ' +
        (ready
          ? 'border-status-success bg-status-success-subtle text-status-success'
          : 'border-status-warning bg-status-warning-subtle text-status-warning')
      }
    >
      {ready ? t('statusReady') : t('statusUnavailable')}
    </p>
  );
}
