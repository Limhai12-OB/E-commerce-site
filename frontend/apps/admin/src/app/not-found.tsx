import Link from 'next/link';
import { useTranslations } from 'next-intl';

export default function NotFound() {
  const t = useTranslations('NotFound');
  return (
    <div className="flex max-w-admin-form flex-col gap-4">
      <h1 className="text-heading-page">{t('title')}</h1>
      <p className="text-body text-text-secondary">{t('body')}</p>
      <p>
        <Link href="/" className="text-text-link underline underline-offset-4">
          {t('home')}
        </Link>
      </p>
    </div>
  );
}
