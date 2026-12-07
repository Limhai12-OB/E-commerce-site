'use client';

import { useId, type ComponentProps, type ReactNode } from 'react';

import { cn } from './cn';

export interface SelectProps extends Omit<ComponentProps<'select'>, 'size'> {
  label: ReactNode;
  hint?: ReactNode;
  error?: ReactNode;
  size?: 'md' | 'sm';
}

/** Native select (accessible on every platform) with the CMP-10 label pattern. */
export function Select({
  label,
  hint,
  error,
  id,
  className,
  size = 'md',
  children,
  ...props
}: SelectProps) {
  const generated = useId();
  const fieldId = id ?? generated;
  const hintId = hint ? `${fieldId}-hint` : undefined;
  const errorId = error ? `${fieldId}-error` : undefined;
  return (
    <div className="flex flex-col gap-2">
      <label htmlFor={fieldId} className="text-label text-text-primary">
        {label}
      </label>
      <select
        {...props}
        id={fieldId}
        aria-invalid={error ? true : undefined}
        aria-describedby={[hintId, errorId].filter(Boolean).join(' ') || undefined}
        className={cn(
          'w-full rounded-md border border-border-strong bg-surface-default px-3 text-body text-text-primary',
          size === 'md' ? 'min-h-control-md py-2' : 'min-h-control-sm py-1',
          error && 'border-2 border-status-error',
          className,
        )}
      >
        {children}
      </select>
      {hint ? (
        <p id={hintId} className="text-small text-text-muted">
          {hint}
        </p>
      ) : null}
      {error ? (
        <p id={errorId} className="text-small text-status-error">
          {error}
        </p>
      ) : null}
    </div>
  );
}
