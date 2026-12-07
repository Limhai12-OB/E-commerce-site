import type { Metadata } from 'next';
import { getTranslations } from 'next-intl/server';

import { CredentialSetupForm } from '@/components/auth/CredentialSetupForm';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('CredentialSetup'))('title'), referrer: 'no-referrer' };
}

export default function CredentialSetupPage() {
  return <CredentialSetupForm />;
}
