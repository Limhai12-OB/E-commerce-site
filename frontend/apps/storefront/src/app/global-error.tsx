'use client';

import '@commerce/tokens/fonts.css';
import './globals.css';

/**
 * Last-resort error page, shown when the root layout itself fails. It renders outside the message provider, so the
 * text is inline in both languages (reviewed with messages/REVIEW.md).
 */
export default function GlobalError({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <html lang="km">
      <body className="flex min-h-dvh items-center justify-center p-6">
        <main className="flex max-w-reading flex-col gap-3">
          <h1 className="text-heading-page">មានបញ្ហាកើតឡើង</h1>
          <p lang="en" className="text-heading-subsection text-text-secondary">
            Something went wrong
          </p>
          {error.digest ? <p className="text-small text-text-muted">Ref: {error.digest}</p> : null}
          <button
            type="button"
            onClick={reset}
            className="min-h-control-md self-start rounded-md bg-brand-primary px-4 py-2 text-button text-text-on-brand"
          >
            ព្យាយាមម្តងទៀត · <span lang="en">Try again</span>
          </button>
        </main>
      </body>
    </html>
  );
}
