import type { Metadata } from 'next';
import Link from 'next/link';
import { getTranslations } from 'next-intl/server';

import { OwnAccount } from '@/components/OwnAccount';
import { requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Account'))('title') };
}

/** The signed-in staff member's own account: password, second factor, recovery codes. */
export default async function AccountPage() {
  const t = await getTranslations('Account');
  const { me } = await requireStaff();
  return (
    <div className="flex max-w-admin-form flex-col gap-8">
      <div className="flex flex-col gap-2">
        <h1 className="text-heading-page">{t('title')}</h1>
        <p className="text-body text-text-secondary">
          {me.fullName} · {me.email}
        </p>
        <p className="text-small text-text-muted">
          {me.roles.length > 0
            ? t('roles', { roles: me.roles.map((r) => r.name).join(', ') })
            : t('noRoles')}
        </p>
      </div>
      {!me.secondFactor.enrolled ? (
        <p className="text-body">
          {t('notEnrolled')}{' '}
          <Link href="/second-factor-enrollment" className="text-text-link underline">
            {t('enrol')}
          </Link>
        </p>
      ) : null}
      <OwnAccount
        email={me.email}
        enrolled={me.secondFactor.enrolled}
        remaining={me.secondFactor.remainingRecoveryCodes}
      />
    </div>
  );
}
