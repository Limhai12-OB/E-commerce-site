import { useTranslations } from 'next-intl';

export default function Loading() {
  const t = useTranslations('Loading');
  return (
    <div
      role="status"
      aria-live="polite"
      className="flex items-center gap-3 py-12 text-text-secondary"
    >
      <svg
        aria-hidden="true"
        viewBox="0 0 24 24"
        className="size-icon-lg animate-spin motion-reduce:animate-none"
        fill="none"
      >
        <circle cx="12" cy="12" r="9" stroke="currentColor" strokeOpacity="0.3" strokeWidth="3" />
        <path
          d="M21 12a9 9 0 0 0-9-9"
          stroke="currentColor"
          strokeWidth="3"
          strokeLinecap="round"
        />
      </svg>
      <span>{t('label')}</span>
    </div>
  );
}
