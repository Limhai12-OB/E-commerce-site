import { describe, expect, it } from 'vitest';

import { safeNextPath } from './safe-next';

describe('return path after sign-in', () => {
  it('keeps dashboard paths, without the base path', () => {
    expect(safeNextPath('/staff/123')).toBe('/staff/123');
    expect(safeNextPath('/admin/audit?outcome=DENIED')).toBe('/audit?outcome=DENIED');
    expect(safeNextPath('/admin')).toBe('/');
  });

  it.each([
    'https://evil.example',
    '//evil.example',
    '/\\evil.example',
    '/%2F%2Fevil.example',
    '/%5Cevil',
    'javascript:alert(1)',
    '/sign-in',
    '/sign-in/second-factor',
    '/credential-setup',
    'staff',
    '',
    null,
    undefined,
    `/${'a'.repeat(400)}`,
    '/x\u0000y',
  ])('refuses %s', (value) => {
    expect(safeNextPath(value as string | null | undefined)).toBe('/');
  });
});
