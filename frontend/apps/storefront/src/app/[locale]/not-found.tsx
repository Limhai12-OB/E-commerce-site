import { useTranslations } from 'next-intl';

import { Link } from '@/i18n/navigation';

export default function NotFound() {
  const t = useTranslations('NotFound');
  return (
    <div className="flex max-w-reading flex-col gap-4 py-8">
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
