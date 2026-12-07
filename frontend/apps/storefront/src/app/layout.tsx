import type { ReactNode } from 'react';

/** The `<html>` element is rendered by `[locale]/layout.tsx`, which knows the page language (NFR-ACC-007). */
export default function RootLayout({ children }: { children: ReactNode }) {
  return children;
}
