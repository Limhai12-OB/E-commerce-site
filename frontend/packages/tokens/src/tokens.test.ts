import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

import { describe, expect, it } from 'vitest';

import { renderThemeCss } from './theme.ts';
import { tokenNames, tokens, type Token, type TokenName } from './tokens.ts';

const designDocument = readFileSync(
  fileURLToPath(new URL('../../../../docs/03-product-design/UI_DESIGN_SYSTEM.md', import.meta.url)),
  'utf8',
);

/** Token rows of the design document: first column is a dotted token name in code format. */
function documentedTokens(): Map<string, string> {
  const rows = new Map<string, string>();
  for (const line of designDocument.split('\n')) {
    const match = /^\| `([a-z][a-z0-9]*(?:\.[a-z0-9-]+)+)` \| ([^|]+) \|/.exec(line);
    if (match?.[1] && match[2]) {
      rows.set(match[1], match[2].trim());
    }
  }
  return rows;
}

describe('design tokens', () => {
  const documented = documentedTokens();

  it('implements exactly the 104 tokens documented in PD-005', () => {
    expect(documented.size).toBe(104);
    expect(tokenNames).toHaveLength(104);
    expect([...tokenNames].sort()).toEqual([...documented.keys()].sort());
  });

  it('uses the documented colour values', () => {
    for (const name of tokenNames.filter((n) => n.startsWith('color.'))) {
      const token: Token = tokens[name as TokenName];
      const hex = /`(#[0-9A-F]{6})`/.exec(documented.get(name) ?? '')?.[1];
      expect(token.kind === 'color' && token.value, name).toBe(hex);
    }
    expect(tokens['color.brand.primary'].value).toBe('#0B5E7E');
  });

  it('uses the documented pixel values for spacing, radii, sizes, and containers', () => {
    const prefixes = [
      'space.',
      'radius.',
      'size.',
      'layout.container.',
      'border.width.',
      'focus.ring.',
    ];
    for (const name of tokenNames.filter((n) => prefixes.some((p) => n.startsWith(p)))) {
      const token = tokens[name as TokenName];
      const documentedValue = documented.get(name) ?? '';
      // First pixel figure of the row, for example "1600" in "Fluid; 1600 px maximum".
      const expected = /(\d+)\s*px|^(\d+)/.exec(documentedValue)?.slice(1).find(Boolean);
      expect(token.kind, name).toBe('dimension');
      if (token.kind === 'dimension') {
        expect(Number.parseInt(token.value, 10), `${name}: ${documentedValue}`).toBe(
          Number(expected ?? 0),
        );
      }
    }
  });

  it('uses Inter for English and Noto Sans Khmer for Khmer', () => {
    expect(tokens['font.family.latin'].value).toMatch(/^"Inter"/);
    expect(tokens['font.family.khmer'].value).toMatch(/^"Noto Sans Khmer"/);
  });

  it('gives Khmer text the documented line heights (PD-005 Section 3.3, rule 3)', () => {
    const ratio = (name: TokenName) => {
      const token: Token = tokens[name];
      if (token.kind !== 'typography' || token.km === 'inherit') {
        throw new Error(`${name} has no Khmer metrics`);
      }
      return token.km.lineHeight / token.km.size;
    };
    for (const heading of [
      'font.display',
      'font.heading.page',
      'font.heading.section',
      'font.heading.subsection',
    ] as const) {
      expect(ratio(heading), heading).toBeGreaterThanOrEqual(1.65);
    }
    for (const body of [
      'font.body',
      'font.body-strong',
      'font.small',
      'font.label',
      'font.table',
      'font.button',
    ] as const) {
      expect(ratio(body), body).toBeGreaterThanOrEqual(1.6);
    }
    // Khmer text is never smaller than 14 px (PD-005 Section 3.3, rule 1); price and code use Latin digits.
    for (const name of tokenNames) {
      const token: Token = tokens[name];
      if (token.kind === 'typography' && token.km !== 'inherit') {
        expect(token.km.size, name).toBeGreaterThanOrEqual(14);
      }
    }
  });
});

describe('generated theme.css', () => {
  const css = renderThemeCss();

  it('is up to date with src/tokens.ts (run `pnpm generate` after changing a token)', () => {
    const committed = readFileSync(
      fileURLToPath(new URL('../css/theme.css', import.meta.url)),
      'utf8',
    );
    expect(committed).toBe(css);
  });

  it('exposes brand colour, focus ring, fonts, and breakpoints to Tailwind', () => {
    expect(css).toContain('--color-brand-primary: #0B5E7E;');
    expect(css).toContain('--color-focus-ring: #1A73C7;');
    expect(css).toContain('--font-khmer: "Noto Sans Khmer"');
    expect(css).toContain('--breakpoint-md: 600px;');
    expect(css).toContain('--spacing-control-md: 44px;');
  });

  it('switches typography metrics for Khmer', () => {
    const khmer = css.slice(css.indexOf(':lang(km) {'));
    expect(khmer).toContain('--font-body-line-height: 28px;');
    expect(css).toContain('--text-body: var(--font-body-size);');
  });

  it('draws a visible focus indicator with the focus tokens', () => {
    expect(css).toMatch(
      /:focus-visible \{\s+outline: var\(--focus-ring-width\) solid var\(--color-focus-ring\);/,
    );
  });
});
