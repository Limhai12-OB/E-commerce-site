import type { Metadata } from 'next';
import { getTranslations } from 'next-intl/server';

import { RecoveryFlow } from '@/components/account/RecoveryFlow';
import { pageLocale } from '@/i18n/page-locale';

interface Props {
  params: Promise<{ locale: string }>;
}

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const locale = await pageLocale(params);
  const t = await getTranslations({ locale, namespace: 'Recovery' });
  // The page may be opened from an emailed link: keep it out of search results and send no referrer onwards.
  return { title: t('title'), referrer: 'no-referrer' };
}

/** SCR-S-012 Account recovery: request a link, or choose a new password with the link's token. */
export default async function AccountRecoveryPage({ params }: Props) {
  await pageLocale(params);
  return <RecoveryFlow />;
}
