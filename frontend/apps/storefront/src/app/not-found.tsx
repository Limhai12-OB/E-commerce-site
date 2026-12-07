import '@commerce/tokens/fonts.css';
import './globals.css';

import Link from 'next/link';

/** Requests outside a language prefix normally redirect (proxy.ts); this page covers the remaining cases. */
export default function RootNotFound() {
  return (
    <html lang="km">
      <body className="flex min-h-dvh items-center justify-center p-6">
        <main className="flex max-w-reading flex-col gap-3 text-center">
          <h1 className="text-heading-page">រកមិនឃើញទំព័រ</h1>
          <p lang="en" className="text-heading-subsection text-text-secondary">
            Page not found
          </p>
          <p>
            <Link href="/km" className="text-text-link underline">
              ទៅទំព័រដើម
            </Link>{' '}
            ·{' '}
            <Link href="/en" lang="en" className="text-text-link underline">
              Go to the home page
            </Link>
          </p>
        </main>
      </body>
    </html>
  );
}
