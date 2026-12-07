import { notFound } from 'next/navigation';

/** Unknown localized addresses render the localized not-found page. */
export default function CatchAll() {
  notFound();
}
