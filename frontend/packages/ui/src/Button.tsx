'use client';

import { cva, type VariantProps } from 'class-variance-authority';
import { useId, type ComponentProps, type MouseEvent, type ReactNode } from 'react';

import { cn } from './cn';

/**
 * CMP-01 Button (docs/03-product-design/UI_DESIGN_SYSTEM.md Section 8.1).
 * Heights are minimum heights so that Khmer text never clips (PD-005 Section 3.3, rule 4).
 */
export const buttonVariants = cva(
  [
    'relative inline-grid place-items-center rounded-md border px-4 text-center',
    'transition-colors duration-(--motion-duration-fast) ease-standard',
    'disabled:cursor-not-allowed disabled:border-transparent disabled:bg-disabled-surface disabled:text-text-disabled',
    'aria-busy:cursor-progress',
  ],
  {
    variants: {
      variant: {
        primary:
          'border-transparent bg-brand-primary text-text-on-brand hover:bg-brand-primary-hover',
        secondary:
          'border-brand-primary bg-surface-default text-brand-primary hover:bg-brand-primary-subtle',
        tertiary:
          'border-transparent bg-transparent text-brand-primary underline-offset-4 hover:bg-brand-primary-subtle',
        destructive:
          'border-transparent bg-status-error text-text-on-brand hover:bg-status-error/90',
      },
      size: {
        lg: 'min-h-control-lg px-6 py-3 text-button',
        md: 'min-h-control-md px-4 py-2 text-button',
        sm: 'min-h-control-sm px-3 py-1 text-button-sm',
      },
    },
    defaultVariants: { variant: 'primary', size: 'md' },
  },
);

export interface ButtonProps extends ComponentProps<'button'>, VariantProps<typeof buttonVariants> {
  /** Shows a spinner and this progress label, keeps the button's width, and ignores further activation. */
  loading?: boolean;
  /** Progress label shown and announced while loading, for example "Placing order". */
  loadingLabel?: string;
  /** Why the button is disabled, shown as text next to it (PD-005: "disabled buttons with a reason show it"). */
  disabledReason?: ReactNode;
}

export function Button({
  variant,
  size,
  loading = false,
  loadingLabel,
  disabledReason,
  disabled,
  className,
  children,
  onClick,
  type = 'button',
  ...props
}: ButtonProps) {
  const reasonId = useId();
  const showReason = Boolean(disabled && disabledReason);

  function handleClick(event: MouseEvent<HTMLButtonElement>) {
    if (loading) {
      // Stays focusable while loading, but cannot be activated twice (PD-005 CMP-01 interaction).
      event.preventDefault();
      return;
    }
    onClick?.(event);
  }

  const describedBy = [props['aria-describedby'], showReason ? reasonId : undefined]
    .filter(Boolean)
    .join(' ');

  const button = (
    <button
      {...props}
      type={type}
      disabled={disabled}
      aria-busy={loading || undefined}
      aria-disabled={loading || undefined}
      aria-describedby={describedBy || undefined}
      onClick={handleClick}
      className={cn(buttonVariants({ variant, size }), className)}
    >
      {/* Both labels share one grid cell, so the width does not change when loading starts. */}
      <span className={cn('col-start-1 row-start-1', loading && 'invisible')}>{children}</span>
      <span
        className={cn(
          'col-start-1 row-start-1 inline-flex items-center gap-2',
          !loading && 'invisible',
        )}
        aria-hidden={!loading}
      >
        <Spinner />
        {loadingLabel}
      </span>
    </button>
  );

  return (
    <>
      {showReason ? (
        <span className="inline-flex flex-col items-start gap-1">
          {button}
          <span id={reasonId} className="text-small text-text-secondary">
            {disabledReason}
          </span>
        </span>
      ) : (
        button
      )}
      {/* Announces the change to assistive technology. */}
      <span role="status" className="sr-only">
        {loading ? loadingLabel : ''}
      </span>
    </>
  );
}

function Spinner() {
  return (
    <svg
      aria-hidden="true"
      viewBox="0 0 24 24"
      className="size-icon-md animate-spin motion-reduce:animate-none"
      fill="none"
    >
      <circle cx="12" cy="12" r="9" stroke="currentColor" strokeOpacity="0.3" strokeWidth="3" />
      <path d="M21 12a9 9 0 0 0-9-9" stroke="currentColor" strokeWidth="3" strokeLinecap="round" />
    </svg>
  );
}
