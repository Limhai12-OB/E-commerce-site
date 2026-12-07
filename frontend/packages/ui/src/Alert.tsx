import type { ReactNode } from 'react';

import { cn } from './cn';

export type Tone = 'info' | 'success' | 'warning' | 'error' | 'neutral';

const toneClasses: Record<Tone, string> = {
  info: 'border-status-info bg-status-info-subtle text-text-primary',
  success: 'border-status-success bg-status-success-subtle text-text-primary',
  warning: 'border-status-warning bg-status-warning-subtle text-text-primary',
  error: 'border-status-error bg-status-error-subtle text-text-primary',
  neutral: 'border-border-default bg-surface-sunken text-text-primary',
};

export interface AlertProps {
  tone?: Tone;
  title?: ReactNode;
  children?: ReactNode;
  className?: string;
  /**
   * `alert` interrupts screen readers (errors the user must act on); `status` is announced politely. Defaults to
   * `alert` for errors and `status` otherwise. Use `none` for messages present when the page loads.
   */
  live?: 'alert' | 'status' | 'none';
  id?: string;
}

/** CMP-15 Alert: inline message with a text label, never colour alone (UI_DESIGN_SYSTEM.md Section 8). */
export function Alert({ tone = 'info', title, children, className, live, id }: AlertProps) {
  const mode = live ?? (tone === 'error' ? 'alert' : 'status');
  const role = mode === 'none' ? undefined : mode;
  return (
    <div
      id={id}
      role={role}
      className={cn(
        'flex flex-col gap-1 rounded-md border-s-4 border px-4 py-3 text-body',
        toneClasses[tone],
        className,
      )}
    >
      {title ? <p className="text-body-strong">{title}</p> : null}
      {children ? <div className="text-body">{children}</div> : null}
    </div>
  );
}
