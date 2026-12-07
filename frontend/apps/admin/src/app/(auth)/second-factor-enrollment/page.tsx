import type { Metadata } from 'next';
import { redirect } from 'next/navigation';
import { getTranslations } from 'next-intl/server';

import { EnrollmentFlow } from '@/components/auth/EnrollmentFlow';
import { staffContext } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Enrollment'))('title') };
}

interface Props {
  searchParams: Promise<{ next?: string | string[] }>;
}

/** Enrollment: required before any permission applies for staff with sensitive permissions, optional otherwise. */
export default async function EnrollmentPage({ searchParams }: Props) {
  const { session, me } = await staffContext();
  if (!session.authenticated) {
    redirect('/sign-in');
  }
  if (session.stage === 'SECOND_FACTOR') {
    redirect('/sign-in/second-factor');
  }
  if (me?.secondFactor.enrolled) {
    redirect('/account');
  }
  const next = (await searchParams).next;
  return (
    <EnrollmentFlow
      required={session.stage === 'ENROLLMENT'}
      next={typeof next === 'string' ? next : undefined}
    />
  );
}
