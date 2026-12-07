import type { Metadata } from 'next';
import { getTranslations } from 'next-intl/server';

import { AccountView } from '@/components/account/AccountView';
import { redirect } from '@/i18n/navigation';
import { pageLocale } from '@/i18n/page-locale';
import { readAccount } from '@/lib/server-api';

interface Props {
  params: Promise<{ locale: string }>;
}

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const locale = await pageLocale(params);
  const t = await getTranslations({ locale, namespace: 'Account' });
  return { title: t('title') };
}

/**
 * SCR-S-013 Account overview. The session is checked on the server against the backend for every request; without a
 * customer session the visitor is sent to sign in and brought back here afterwards.
 */
export default async function AccountPage({ params }: Props) {
  const locale = await pageLocale(params);
  const result = await readAccount();
  if (!result) {
    redirect({ href: { pathname: '/sign-in', query: { next: '/account' } }, locale });
    return null;
  }
  return <AccountView initial={result.account} initialEtag={result.etag} />;
}
