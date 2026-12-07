import type { Metadata } from 'next';
import { getTranslations } from 'next-intl/server';

import { AccessDenied } from '@/components/AccessDenied';
import { CreateStaffForm } from '@/components/staff/CreateStaffForm';
import { hasAny } from '@/lib/navigation';
import { requireStaff } from '@/lib/server-api';

export async function generateMetadata(): Promise<Metadata> {
  return { title: (await getTranslations('Staff'))('addTitle') };
}

export default async function NewStaffPage() {
  const { me } = await requireStaff();
  if (!hasAny(me.permissions, 'STAFF_MANAGE')) {
    return <AccessDenied />;
  }
  return <CreateStaffForm />;
}
