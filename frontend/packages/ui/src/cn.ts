import { clsx, type ClassValue } from 'clsx';
import { extendTailwindMerge } from 'tailwind-merge';

/** Text utilities generated from the PD-005 type scale (font.* tokens), so tailwind-merge treats them as font sizes. */
const textRoles = [
  'display',
  'heading-page',
  'heading-section',
  'heading-subsection',
  'body',
  'body-strong',
  'small',
  'label',
  'caption',
  'table',
  'button',
  'button-sm',
  'price',
  'code',
];

const merge = extendTailwindMerge({
  extend: { classGroups: { 'font-size': [{ text: textRoles }] } },
});

/** Joins class names and resolves conflicting Tailwind utilities (shadcn/ui convention). */
export function cn(...inputs: ClassValue[]): string {
  return merge(clsx(inputs));
}
