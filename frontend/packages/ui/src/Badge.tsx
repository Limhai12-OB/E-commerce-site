import type { ReactNode } from 'react';

import type { Tone } from './Alert';
import { cn } from './cn';

const toneClasses: Record<Tone, string> = {
  info: 'bg-status-info-subtle text-status-info',
  success: 'bg-status-success-subtle text-status-success',
  warning: 'bg-status-warning-subtle text-status-warning',
  error: 'bg-status-error-subtle text-status-error',
  neutral: 'bg-status-neutral-subtle text-status-neutral',
};

/** CMP-17 Status badge: text always present, colour only reinforces it. */
export function Badge({
  tone = 'neutral',
  children,
  className,
}: {
  tone?: Tone;
  children: ReactNode;
  className?: string;
}) {
  return (
    <span
      className={cn(
        'inline-flex items-center rounded-sm px-2 text-caption whitespace-nowrap',
        toneClasses[tone],
        className,
      )}
    >
      {children}
    </span>
  );
}
