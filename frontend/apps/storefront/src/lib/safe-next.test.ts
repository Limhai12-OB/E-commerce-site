// @vitest-environment node
import { describe, expect, it } from 'vitest';

import { keptHash, keptQuery } from '@/components/LanguageSwitcher';

import { safeNextPath } from './safe-next';

describe('safeNextPath', () => {
  it.each([
    ['/account', '/account'],
    ['/km/account', '/account'],
    ['/en', '/'],
    ['/account?tab=password', '/account?tab=password'],
  ])('keeps %s as %s', (input, expected) => {
    expect(safeNextPath(input)).toBe(expected);
  });

  it.each([
    'https://evil.example/',
    '//evil.example',
    '/\\\\evil.example',
    '/%2F%2Fevil.example',
    '/%5Cevil.example',
    'javascript:alert(1)',
    '/javascript:alert(1)',
    'account',
    '/sign-in',
    '/register',
    '/a\u0000b',
    `/${'a'.repeat(300)}`,
    undefined,
    '',
  ])('refuses %s', (input) => {
    expect(safeNextPath(input)).toBe('/account');
  });
});

describe('language switching keeps state but no secrets (F-05)', () => {
  it('keeps ordinary query parameters and drops token-like ones', () => {
    expect(
      keptQuery(new URLSearchParams('page=2&q=rice&token=abc&recoveryCode=x&next=%2Faccount')),
    ).toEqual({
      page: '2',
      q: 'rice',
      next: '/account',
    });
  });

  it('keeps in-page anchors only', () => {
    expect(keptHash('#details')).toBe('details');
    expect(keptHash('#token=abcdef')).toBeUndefined();
    expect(keptHash('')).toBeUndefined();
  });
});
