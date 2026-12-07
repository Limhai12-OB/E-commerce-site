'use client';

import { useId, type ComponentProps, type ReactNode } from 'react';

import { cn } from './cn';

export interface TextInputProps extends Omit<ComponentProps<'input'>, 'size'> {
  /** Always visible; the placeholder is never used as the label (PD-005 CMP-10). */
  label: ReactNode;
  /** Optional hint shown under the field and associated with it. */
  hint?: ReactNode;
  /** Error message; marks the field invalid and is associated with it. */
  error?: ReactNode;
  /** `md` 44 px (storefront, touch), `sm` 36 px (dashboard on desktop). */
  size?: 'md' | 'sm';
}

/**
 * CMP-10 Text input (docs/03-product-design/UI_DESIGN_SYSTEM.md Section 8.2). The control uses a minimum height, not a
 * fixed height, so that Khmer text with stacked marks is never clipped.
 */
export function TextInput({
  label,
  hint,
  error,
  size = 'md',
  id,
  className,
  type = 'text',
  disabled,
  readOnly,
  ...props
}: TextInputProps) {
  const generatedId = useId();
  const inputId = id ?? generatedId;
  const hintId = hint ? `${inputId}-hint` : undefined;
  const errorId = error ? `${inputId}-error` : undefined;
  const describedBy =
    [props['aria-describedby'], hintId, errorId].filter(Boolean).join(' ') || undefined;

  return (
    <div className="flex flex-col gap-2">
      <label htmlFor={inputId} className="text-label text-text-primary">
        {label}
      </label>
      <div className="flex flex-col gap-1">
        <input
          {...props}
          id={inputId}
          type={type}
          disabled={disabled}
          readOnly={readOnly}
          aria-invalid={error ? true : undefined}
          aria-describedby={describedBy}
          className={cn(
            'w-full rounded-md border border-border-strong bg-surface-default px-3 text-body text-text-primary',
            'placeholder:text-text-muted hover:border-text-secondary',
            'transition-colors duration-(--motion-duration-fast) ease-standard',
            size === 'md' ? 'min-h-control-md py-2' : 'min-h-control-sm py-1',
            error && 'border-2 border-status-error hover:border-status-error',
            readOnly && 'bg-surface-sunken',
            disabled &&
              'cursor-not-allowed border-border-default bg-disabled-surface text-text-disabled',
            className,
          )}
        />
        {hint ? (
          <p id={hintId} className="text-small text-text-muted">
            {hint}
          </p>
        ) : null}
        {error ? (
          <p id={errorId} className="flex items-start gap-1 text-small text-status-error">
            <svg
              aria-hidden="true"
              viewBox="0 0 20 20"
              className="mt-1 size-icon-sm shrink-0"
              fill="currentColor"
            >
              <path d="M10 1.5a8.5 8.5 0 1 0 0 17 8.5 8.5 0 0 0 0-17Zm-.9 4.5h1.8v5.5H9.1V6Zm0 7.2h1.8V15H9.1v-1.8Z" />
            </svg>
            <span>{error}</span>
          </p>
        ) : null}
      </div>
    </div>
  );
}
