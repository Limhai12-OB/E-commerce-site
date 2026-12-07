'use client';

import { isApiError } from '@commerce/api-client';
import { useTranslations } from 'next-intl';
import { useEffect, useState } from 'react';

import { Link, usePathname } from '@/i18n/navigation';
import { store } from '@/lib/api';

/**
 * Account entry in the header: "Sign in" for visitors, "My account" for signed-in customers. Asks the backend on
 * each page (the session cookie is HttpOnly), so it never shows a stale state after signing in or out.
 */
export function AccountNav() {
  const t = useTranslations('Header');
  const pathname = usePathname();
  const [signedIn, setSignedIn] = useState<boolean | null>(null);

  useEffect(() => {
    const controller = new AbortController();
    store
      .session(controller.signal)
      .then((session) => setSignedIn(session.authenticated))
      .catch((error: unknown) => {
        if (!(isApiError(error) && error.code === 'REQUEST_ABORTED')) {
          setSignedIn(false);
        }
      });
    return () => controller.abort();
  }, [pathname]);

  const className =
    'inline-flex min-h-touch-min items-center rounded-md px-3 text-label text-brand-primary hover:bg-brand-primary-subtle';
  if (signedIn) {
    return (
      <Link
        href="/account"
        className={className}
        aria-current={pathname === '/account' ? 'page' : undefined}
      >
        {t('account')}
      </Link>
    );
  }
  // While unknown, show the sign-in link: it leads to the account page anyway once signed in.
  return (
    <Link
      href="/sign-in"
      className={className}
      aria-current={pathname === '/sign-in' ? 'page' : undefined}
    >
      {t('signIn')}
    </Link>
  );
}
