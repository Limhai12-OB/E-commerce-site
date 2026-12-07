import type { Metadata } from 'next';
import { getTranslations } from 'next-intl/server';

import { SignInForm } from '@/components/account/SignInForm';
import { redirect } from '@/i18n/navigation';
import { pageLocale } from '@/i18n/page-locale';
import { readAccount } from '@/lib/server-api';
import { safeNextPath } from '@/lib/safe-next';

interface Props {
  params: Promise<{ locale: string }>;
  searchParams: Promise<{ next?: string | string[]; notice?: string | string[] }>;
}

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const locale = await pageLocale(params);
  const t = await getTranslations({ locale, namespace: 'SignIn' });
  return { title: t('title') };
}

/** SCR-S-010 Sign in. A customer who is already signed in goes straight on. */
export default async function SignInPage({ params, searchParams }: Props) {
  const locale = await pageLocale(params);
  const query = await searchParams;
  const next = typeof query.next === 'string' ? query.next : undefined;
  const notice = typeof query.notice === 'string' ? query.notice : undefined;
  if (notice !== 'signed-out' && (await readAccount())) {
    redirect({ href: safeNextPath(next), locale });
  }
  return <SignInForm next={next} notice={notice} />;
}
