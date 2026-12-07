import type { ReactNode } from 'react';

/** CMP-22 Empty state: says what is missing and, where possible, what to do. Never invented data. */
export function EmptyState({
  title,
  children,
  action,
}: {
  title: ReactNode;
  children?: ReactNode;
  action?: ReactNode;
}) {
  return (
    <div className="flex flex-col items-start gap-2 rounded-lg border border-dashed border-border-strong bg-surface-default px-6 py-8">
      <p className="text-body-strong text-text-primary">{title}</p>
      {children ? <div className="text-body text-text-secondary">{children}</div> : null}
      {action}
    </div>
  );
}
