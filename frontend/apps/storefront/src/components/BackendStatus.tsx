import { getTranslations } from 'next-intl/server';

import { readBackendReadiness } from '@/lib/backend';

/** Shows whether the backend readiness probe answers, read on the server through the internal URL. */
export async function BackendStatus() {
  const [t, readiness] = await Promise.all([getTranslations('Home'), readBackendReadiness()]);
  const ready = readiness === 'ready';
  return (
    <p
      data-testid="backend-status"
      data-state={readiness}
      className={
        'flex items-start gap-2 rounded-md border px-4 py-3 text-body ' +
        (ready
          ? 'border-status-success bg-status-success-subtle text-status-success'
          : 'border-status-warning bg-status-warning-subtle text-status-warning')
      }
    >
      <svg
        aria-hidden="true"
        viewBox="0 0 20 20"
        className="mt-1 size-icon-md shrink-0"
        fill="currentColor"
      >
        {ready ? (
          <path d="M10 1.5a8.5 8.5 0 1 0 0 17 8.5 8.5 0 0 0 0-17Zm-1.4 12.3L5 10.2l1.3-1.3 2.3 2.3 5.1-5.1L15 7.4z" />
        ) : (
          <path d="M10 1.5a8.5 8.5 0 1 0 0 17 8.5 8.5 0 0 0 0-17Zm-.9 4.5h1.8v5.5H9.1V6Zm0 7.2h1.8V15H9.1v-1.8Z" />
        )}
      </svg>
      <span>{ready ? t('statusReady') : t('statusUnavailable')}</span>
    </p>
  );
}
