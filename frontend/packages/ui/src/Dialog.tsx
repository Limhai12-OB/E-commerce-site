'use client';

import { useEffect, useId, useRef, type FormEvent, type ReactNode } from 'react';

import { Button } from './Button';

export interface ConfirmDialogProps {
  open: boolean;
  title: ReactNode;
  description?: ReactNode;
  /** Extra fields, for example a required reason. */
  children?: ReactNode;
  confirmLabel: string;
  cancelLabel: string;
  loadingLabel?: string;
  loading?: boolean;
  tone?: 'primary' | 'destructive';
  /** Error from the last attempt, shown inside the dialog. */
  error?: ReactNode;
  onConfirm: () => void;
  onCancel: () => void;
}

/**
 * CMP-19 Confirmation dialog on the native `<dialog>` element: modal, focus moves into it and returns to the opener
 * when it closes, Escape cancels, and the page behind is inert.
 */
export function ConfirmDialog({
  open,
  title,
  description,
  children,
  confirmLabel,
  cancelLabel,
  loadingLabel,
  loading = false,
  tone = 'primary',
  error,
  onConfirm,
  onCancel,
}: ConfirmDialogProps) {
  const ref = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const descriptionId = useId();

  useEffect(() => {
    const dialog = ref.current;
    if (!dialog) {
      return;
    }
    if (open && !dialog.open) {
      if (typeof dialog.showModal === 'function') {
        dialog.showModal();
      } else {
        dialog.setAttribute('open', '');
      }
    } else if (!open && dialog.open) {
      if (typeof dialog.close === 'function') {
        dialog.close();
      } else {
        dialog.removeAttribute('open');
      }
    }
  }, [open]);

  function submit(event: FormEvent) {
    event.preventDefault();
    if (!loading) {
      onConfirm();
    }
  }

  return (
    <dialog
      ref={ref}
      aria-labelledby={titleId}
      aria-describedby={description ? descriptionId : undefined}
      onCancel={(event) => {
        event.preventDefault();
        if (!loading) {
          onCancel();
        }
      }}
      className="m-auto w-[min(32rem,calc(100vw-2rem))] rounded-lg border border-border-default bg-surface-elevated p-0 text-text-primary shadow-lg backdrop:bg-overlay-scrim"
    >
      {open ? (
        <form onSubmit={submit} className="flex flex-col gap-4 p-6">
          <h2 id={titleId} className="text-heading-subsection">
            {title}
          </h2>
          {description ? (
            <div id={descriptionId} className="text-body text-text-secondary">
              {description}
            </div>
          ) : null}
          {children}
          {error ? (
            <div
              role="alert"
              className="rounded-md border border-status-error bg-status-error-subtle px-3 py-2 text-small"
            >
              {error}
            </div>
          ) : null}
          <div className="flex flex-wrap justify-end gap-2">
            <Button type="button" variant="secondary" onClick={onCancel} disabled={loading}>
              {cancelLabel}
            </Button>
            <Button
              type="submit"
              variant={tone === 'destructive' ? 'destructive' : 'primary'}
              loading={loading}
              {...(loadingLabel ? { loadingLabel } : {})}
            >
              {confirmLabel}
            </Button>
          </div>
        </form>
      ) : null}
    </dialog>
  );
}
