// @vitest-environment node
import { describe, expect, it } from 'vitest';

import en from '../../messages/en.json';
import km from '../../messages/km.json';

function flatten(value: unknown, prefix = ''): Map<string, string> {
  const result = new Map<string, string>();
  for (const [key, child] of Object.entries(value as Record<string, unknown>)) {
    const path = prefix ? `${prefix}.${key}` : key;
    if (typeof child === 'string') {
      result.set(path, child);
    } else {
      for (const [k, v] of flatten(child, path)) {
        result.set(k, v);
      }
    }
  }
  return result;
}

const KHMER = /[ក-៿]/;

describe('message catalogs', () => {
  const english = flatten(en);
  const khmer = flatten(km);

  it('have the same keys in Khmer and English', () => {
    expect([...khmer.keys()].sort()).toEqual([...english.keys()].sort());
  });

  it('have no empty messages', () => {
    for (const [key, text] of [...english, ...khmer]) {
      expect(text.trim(), key).not.toBe('');
    }
  });

  it('write every Khmer message in Khmer script and keep placeholders', () => {
    for (const [key, text] of khmer) {
      expect(text, key).toMatch(KHMER);
      const placeholders = (s: string) => (s.match(/\{\w+\}/g) ?? []).sort();
      expect(placeholders(text), key).toEqual(placeholders(english.get(key) ?? ''));
    }
  });

  it('are all listed for linguistic review', async () => {
    const { readFileSync } = await import('node:fs');
    const review = readFileSync(new URL('../../messages/REVIEW.md', import.meta.url), 'utf8');
    for (const key of khmer.keys()) {
      expect(review, key).toContain(`\`${key}\``);
    }
  });
});
