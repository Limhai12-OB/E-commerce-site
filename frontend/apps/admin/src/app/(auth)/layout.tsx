import { useTranslations } from 'next-intl';
import type { ReactNode } from 'react';

/** Sign-in, second factor, enrollment, and credential setup: no navigation, nothing that needs a session. */
export default function AuthLayout({ children }: { children: ReactNode }) {
  const t = useTranslations('Shell');
  return (
    <div className="flex min-h-dvh flex-col items-center bg-background-default px-4 py-10">
      <p className="mb-8 flex flex-wrap items-baseline gap-x-2">
        <span className="text-heading-subsection text-brand-secondary">{t('product')}</span>
        <span className="text-small text-text-muted">{t('identity')}</span>
      </p>
      <main
        id="main"
        tabIndex={-1}
        className="w-full max-w-admin-form rounded-lg border border-border-default bg-surface-default p-6 shadow-sm sm:p-8"
      >
        {children}
      </main>
    </div>
  );
}
