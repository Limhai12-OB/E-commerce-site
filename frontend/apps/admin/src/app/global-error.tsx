'use client';

import '@commerce/tokens/fonts.css';
import './globals.css';

/** Last-resort error page, shown when the root layout itself fails (outside the message provider). */
export default function GlobalError({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <html lang="en">
      <body className="flex min-h-dvh items-center justify-center p-6">
        <main className="flex max-w-reading flex-col gap-3">
          <h1 className="text-heading-page">Something went wrong</h1>
          {error.digest ? (
            <p className="text-small text-text-muted">Reference: {error.digest}</p>
          ) : null}
          <button
            type="button"
            onClick={reset}
            className="min-h-control-md self-start rounded-md bg-brand-primary px-4 py-2 text-button text-text-on-brand"
          >
            Try again
          </button>
        </main>
      </body>
    </html>
  );
}
