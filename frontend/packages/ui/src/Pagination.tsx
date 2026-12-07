import type { ReactNode } from 'react';

import { cn } from './cn';

export interface PaginationProps {
  /** Accessible name of the navigation region. */
  label: string;
  previous?: { href: string; label: ReactNode } | undefined;
  next?: { href: string; label: ReactNode } | undefined;
  /** For example "Page 2 of 5". */
  status?: ReactNode;
  /** Renders links; defaults to `<a>`. Pass the framework link component for client navigation. */
  LinkComponent?: (props: {
    href: string;
    className: string;
    children: ReactNode;
    rel?: string;
  }) => ReactNode;
}

const linkClass =
  'inline-flex min-h-control-sm items-center rounded-md border border-border-strong px-3 text-label text-brand-primary hover:bg-brand-primary-subtle';

function PlainLink({
  href,
  className,
  rel,
  children,
}: {
  href: string;
  className: string;
  children: ReactNode;
  rel?: string;
}) {
  return (
    <a href={href} className={className} rel={rel}>
      {children}
    </a>
  );
}

/** CMP-21 Pagination as links (works without JavaScript; each page has its own address). */
export function Pagination({ label, previous, next, status, LinkComponent }: PaginationProps) {
  const Link = LinkComponent ?? PlainLink;
  return (
    <nav aria-label={label} className="flex flex-wrap items-center gap-3">
      {previous ? (
        <Link href={previous.href} className={linkClass} rel="prev">
          {previous.label}
        </Link>
      ) : null}
      {status ? <span className="text-small text-text-secondary">{status}</span> : null}
      {next ? (
        <Link href={next.href} className={cn(linkClass)} rel="next">
          {next.label}
        </Link>
      ) : null}
    </nav>
  );
}
