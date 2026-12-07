'use client';

import { ConfirmDialog } from '@commerce/ui';
import { usePathname, useRouter } from 'next/navigation';
import { useTranslations } from 'next-intl';
import { useCallback, useEffect, useRef, useState } from 'react';

import { ACTIVITY_EVENT, admin, UNAUTHORIZED_EVENT } from '@/lib/api';

/** How long before the idle limit the warning appears (SCR-A-001: "a warning a short time before inactivity expiry"). */
const WARNING_SECONDS = 120;

/**
 * Session expiration feedback (TGT-16, proposed): warns before the idle limit with "Stay signed in", and sends the
 * staff member to sign in when the backend reports the session as ended. Page changes and API calls count as
 * activity; the backend's own idle and absolute limits remain authoritative.
 */
export function SessionWatch({
  idleTimeoutSeconds,
  absoluteExpiresAt,
}: {
  idleTimeoutSeconds: number;
  absoluteExpiresAt: string | null;
}) {
  const t = useTranslations('Session');
  const router = useRouter();
  const pathname = usePathname();
  const lastActivity = useRef(0);
  const [warning, setWarning] = useState(false);
  const [busy, setBusy] = useState(false);

  const ended = useCallback(() => {
    const next = window.location.pathname.replace(/^\/admin/, '') + window.location.search;
    router.replace(`/sign-in?notice=expired&next=${encodeURIComponent(next || '/')}`);
    router.refresh();
  }, [router]);

  useEffect(() => {
    lastActivity.current = Date.now();
  }, [pathname]);

  useEffect(() => {
    lastActivity.current = Date.now();
    const onActivity = () => {
      lastActivity.current = Date.now();
    };
    window.addEventListener(ACTIVITY_EVENT, onActivity);
    window.addEventListener(UNAUTHORIZED_EVENT, ended);
    const timer = window.setInterval(() => {
      const now = Date.now();
      const idleLeft = idleTimeoutSeconds * 1000 - (now - lastActivity.current);
      const absoluteLeft = absoluteExpiresAt
        ? new Date(absoluteExpiresAt).getTime() - now
        : Number.POSITIVE_INFINITY;
      if (idleLeft <= 0 || absoluteLeft <= 0) {
        window.clearInterval(timer);
        ended();
      } else {
        setWarning(idleTimeoutSeconds > 0 && idleLeft <= WARNING_SECONDS * 1000);
      }
    }, 5000);
    return () => {
      window.clearInterval(timer);
      window.removeEventListener(ACTIVITY_EVENT, onActivity);
      window.removeEventListener(UNAUTHORIZED_EVENT, ended);
    };
  }, [idleTimeoutSeconds, absoluteExpiresAt, ended]);

  async function stay() {
    setBusy(true);
    try {
      const session = await admin.session();
      if (!session.authenticated) {
        ended();
        return;
      }
      setWarning(false);
    } finally {
      setBusy(false);
    }
  }

  return (
    <ConfirmDialog
      open={warning}
      title={t('warningTitle')}
      description={t('warningBody')}
      confirmLabel={t('stay')}
      cancelLabel={t('signOutNow')}
      loading={busy}
      loadingLabel={t('staying')}
      onConfirm={stay}
      onCancel={async () => {
        try {
          await admin.signOut();
        } finally {
          router.replace('/sign-in?notice=signed-out');
          router.refresh();
        }
      }}
    />
  );
}
