import type { Metadata } from 'next';
import { redirect } from 'next/navigation';
import { getTranslations } from 'next-intl/server';

import { SecondFactorForm } from '@/components/auth/SecondFactorForm';
import { staffContext } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('SecondFactor'))('title') };
}

interface Props {
  searchParams: Promise<{ next?: string | string[] }>;
}

export default async function SecondFactorPage({ searchParams }: Props) {
  const { session } = await staffContext();
  if (!session.authenticated) {
    redirect('/sign-in?notice=expired');
  }
  if (session.stage !== 'SECOND_FACTOR') {
    redirect(session.stage === 'ENROLLMENT' ? '/second-factor-enrollment' : '/');
  }
  const next = (await searchParams).next;
  return <SecondFactorForm next={typeof next === 'string' ? next : undefined} />;
}
