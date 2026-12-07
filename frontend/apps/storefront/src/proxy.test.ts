// @vitest-environment node
import { NextRequest } from 'next/server';
import { describe, expect, it } from 'vitest';

import proxy from './proxy';

function request(path: string, cookie?: string) {
  return new NextRequest(new URL(path, 'http://localhost:3000'), {
    headers: cookie ? { cookie } : {},
  });
}

describe('storefront proxy', () => {
  it('sends a first visit to Khmer', () => {
    const response = proxy(request('/'));
    expect(response.status).toBe(307);
    expect(response.headers.get('location')).toBe('http://localhost:3000/km');
  });

  it('sends a returning visitor to the stored language', () => {
    expect(proxy(request('/', 'NEXT_LOCALE=en')).headers.get('location')).toBe(
      'http://localhost:3000/en',
    );
  });

  it('ignores an unknown stored language', () => {
    expect(proxy(request('/', 'NEXT_LOCALE=fr')).headers.get('location')).toBe(
      'http://localhost:3000/km',
    );
  });

  it('keeps the path and query when adding the language', () => {
    expect(proxy(request('/track?ref=1')).headers.get('location')).toBe(
      'http://localhost:3000/km/track?ref=1',
    );
  });

  it('does not redirect localized addresses', () => {
    const response = proxy(request('/en'));
    expect(response.headers.get('location')).toBeNull();
    expect(response.status).toBe(200);
  });
});
