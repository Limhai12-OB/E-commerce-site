// @vitest-environment node
import { contentSecurityPolicy } from '@commerce/config/security';
import { NextRequest } from 'next/server';
import { describe, expect, it } from 'vitest';

import proxy from './proxy';

function page(path: string) {
  return proxy(new NextRequest(new URL(path, 'http://localhost:3000')));
}

function directive(policy: string, name: string): string[] {
  const found = policy
    .split(';')
    .map((part) => part.trim())
    .find((part) => part.startsWith(`${name} `));
  return found ? found.split(/\s+/).slice(1) : [];
}

describe('content security policy (F-01)', () => {
  it('gives every page a fresh nonce and passes it to the render', () => {
    const first = page('/km').headers;
    const second = page('/km').headers;
    const policy = first.get('content-security-policy') ?? '';
    const nonce = directive(policy, 'script-src').find((v) => v.startsWith("'nonce-"));
    expect(nonce).toMatch(/^'nonce-[A-Za-z0-9+/=]{24}'$/);
    expect(second.get('content-security-policy')).not.toBe(policy);
    expect(first.get('x-middleware-request-content-security-policy')).toBe(policy);
    expect(first.get('x-middleware-override-headers')).toContain('content-security-policy');
  });

  it('never allows inline or evaluated script outside development', () => {
    const policy = contentSecurityPolicy({ nonce: 'abc', development: false, https: true });
    expect(directive(policy, 'script-src')).toEqual(["'self'", "'nonce-abc'", "'strict-dynamic'"]);
    expect(policy).not.toContain('unsafe-eval');
    expect(directive(policy, 'style-src')).toEqual(["'self'", "'nonce-abc'"]);
    expect(directive(policy, 'object-src')).toEqual(["'none'"]);
    expect(directive(policy, 'frame-ancestors')).toEqual(["'none'"]);
    expect(directive(policy, 'base-uri')).toEqual(["'self'"]);
    expect(directive(policy, 'form-action')).toEqual(["'self'"]);
    expect(directive(policy, 'connect-src')).toEqual(["'self'"]);
    expect(policy).toContain('upgrade-insecure-requests');
  });

  it('keeps development exceptions out of the production policy', () => {
    const development = contentSecurityPolicy({ nonce: 'n', development: true, https: false });
    expect(directive(development, 'script-src')).toContain("'unsafe-eval'");
    expect(development).not.toContain('upgrade-insecure-requests');
  });

  it('sends HSTS only over HTTPS', () => {
    expect(page('/en').headers.get('strict-transport-security')).toBeNull();
    const secure = proxy(new NextRequest(new URL('/en', 'https://shop.example.test')));
    expect(secure.headers.get('strict-transport-security')).toContain('max-age=31536000');
  });
});
