import type { Metadata } from 'next';
import { redirect } from 'next/navigation';
import { getTranslations } from 'next-intl/server';

import { SignInForm } from '@/components/auth/SignInForm';
import { safeNextPath } from '@/lib/safe-next';
import { staffContext } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('SignIn'))('title') };
}

interface Props {
  searchParams: Promise<{ next?: string | string[]; notice?: string | string[] }>;
}

/** SCR-A-001. A staff member already signed in continues where the session stands. */
export default async function SignInPage({ searchParams }: Props) {
  const query = await searchParams;
  const next = typeof query.next === 'string' ? query.next : undefined;
  const notice = typeof query.notice === 'string' ? query.notice : undefined;
  const { session, me } = await staffContext();
  if (me) {
    redirect(safeNextPath(next));
  }
  if (session.authenticated && session.stage === 'SECOND_FACTOR') {
    redirect('/sign-in/second-factor');
  }
  if (session.authenticated && session.stage === 'ENROLLMENT') {
    redirect('/second-factor-enrollment');
  }
  return <SignInForm next={next} notice={notice} />;
}
