import Link from 'next/link';
import { useTranslations } from 'next-intl';

/**
 * Shown instead of a page the staff member may not use (the backend refused, or the permission is missing). It does
 * not say what the page contains.
 */
export function AccessDenied() {
  const t = useTranslations('AccessDenied');
  return (
    <div className="flex max-w-admin-form flex-col gap-4" data-testid="access-denied">
      <h1 className="text-heading-page">{t('title')}</h1>
      <p className="text-body text-text-secondary">{t('body')}</p>
      <Link href="/" className="self-start text-text-link underline">
        {t('home')}
      </Link>
    </div>
  );
}
