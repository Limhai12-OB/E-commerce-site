import type { Metadata } from 'next';
import { getTranslations } from 'next-intl/server';

import { RegisterForm } from '@/components/account/RegisterForm';
import { pageLocale } from '@/i18n/page-locale';

interface Props {
  params: Promise<{ locale: string }>;
}

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const locale = await pageLocale(params);
  const t = await getTranslations({ locale, namespace: 'Register' });
  return { title: t('title') };
}

/** SCR-S-011 Registration. Email verification is not a precondition in Release 1 (FR-ACC-001). */
export default async function RegisterPage({ params }: Props) {
  await pageLocale(params);
  return <RegisterForm />;
}
