'use client';

import { useId, type ComponentProps, type ReactNode } from 'react';

import { cn } from './cn';

export interface TextAreaProps extends ComponentProps<'textarea'> {
  label: ReactNode;
  hint?: ReactNode;
  error?: ReactNode;
}

/** Multi-line text field with the same label, hint, and error pattern as CMP-10. */
export function TextArea({ label, hint, error, id, className, ...props }: TextAreaProps) {
  const generated = useId();
  const fieldId = id ?? generated;
  const hintId = hint ? `${fieldId}-hint` : undefined;
  const errorId = error ? `${fieldId}-error` : undefined;
  return (
    <div className="flex flex-col gap-2">
      <label htmlFor={fieldId} className="text-label text-text-primary">
        {label}
      </label>
      <textarea
        {...props}
        id={fieldId}
        aria-invalid={error ? true : undefined}
        aria-describedby={[hintId, errorId].filter(Boolean).join(' ') || undefined}
        className={cn(
          'min-h-24 w-full rounded-md border border-border-strong bg-surface-default px-3 py-2 text-body text-text-primary',
          error && 'border-2 border-status-error',
          className,
        )}
      />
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
