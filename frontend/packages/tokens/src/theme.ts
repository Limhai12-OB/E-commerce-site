import { cssVariableName, tokens, type Token, type TokenName, type TypeMetrics } from './tokens.ts';

/**
 * Renders css/theme.css: the tokens as a Tailwind CSS 4 theme plus plain custom properties and base styles.
 *
 * - Colours, font families, spacing, component sizes, breakpoints, containers, radii, shadows, and easing become
 *   Tailwind theme variables, so utilities such as `bg-brand-primary`, `p-4`, `h-control-md`, `max-w-storefront`,
 *   `rounded-md`, and `shadow-sm` exist. Tailwind's own default palette, type scale, and breakpoints are removed so
 *   that only PD-005 values are available.
 * - Typography uses English metrics by default and Khmer metrics wherever `:lang(km)` applies (PD-005 Section 3.2);
 *   `text-*` utilities read the language-dependent variables at the element, so mixed-language pages are correct.
 */
export function renderThemeCss(): string {
  const entries = Object.entries(tokens) as [TokenName, Token][];
  const of = (prefix: string) => entries.filter(([name]) => name.startsWith(prefix));
  const tail = (name: string, prefix: string) => name.slice(prefix.length).replace(/\./g, '-');

  const theme: string[] = [];
  const inline: string[] = [];
  const root: string[] = [];
  const en: string[] = [];
  const km: string[] = [];

  theme.push('  --color-*: initial;');
  for (const [name, token] of of('color.')) {
    theme.push(`  --color-${tail(name, 'color.')}: ${value(token)};`);
  }

  theme.push('  --font-*: initial;');
  for (const [name, token] of of('font.family.')) {
    theme.push(`  --font-${tail(name, 'font.family.')}: ${value(token)};`);
  }
  theme.push('  --default-font-family: var(--font-latin);');
  theme.push('  --default-mono-font-family: var(--font-mono);');

  theme.push('  --spacing-*: initial;');
  for (const [name, token] of of('space.')) {
    theme.push(`  --spacing-${tail(name, 'space.')}: ${value(token)};`);
  }
  for (const [name, token] of of('size.')) {
    theme.push(`  --spacing-${tail(name, 'size.')}: ${value(token)};`);
  }

  theme.push('  --breakpoint-*: initial;');
  for (const [name, token] of of('breakpoint.')) {
    if (name === 'breakpoint.xs') {
      root.push(`  ${cssVariableName(name)}: ${value(token)};`);
    } else {
      theme.push(`  --breakpoint-${tail(name, 'breakpoint.')}: ${value(token)};`);
    }
  }

  theme.push('  --container-*: initial;');
  for (const [name, token] of of('layout.container.')) {
    theme.push(`  --container-${tail(name, 'layout.container.')}: ${value(token)};`);
  }

  theme.push('  --radius-*: initial;');
  for (const [name, token] of of('radius.')) {
    theme.push(`  --radius-${tail(name, 'radius.')}: ${value(token)};`);
  }

  theme.push('  --shadow-*: initial;');
  for (const [name, token] of of('shadow.')) {
    theme.push(`  --shadow-${tail(name, 'shadow.')}: ${value(token)};`);
  }

  theme.push('  --ease-*: initial;');
  theme.push(`  --ease-standard: ${value(tokens['motion.easing.standard'])};`);

  for (const [name, token] of entries) {
    if (token.kind === 'grid') {
      const size = tail(name, 'layout.grid.columns-');
      root.push(`  --layout-grid-columns-${size}: ${token.columns};`);
      root.push(`  --layout-grid-gutter-${size}: ${token.gutter};`);
      root.push(`  --layout-grid-margin-${size}: ${token.margin};`);
      if (token.wideMargin) {
        root.push(`  --layout-grid-margin-${size}-wide: ${token.wideMargin};`);
      }
    }
  }
  for (const prefix of ['border.width.', 'focus.ring.', 'motion.duration.', 'z.']) {
    for (const [name, token] of of(prefix)) {
      root.push(`  ${cssVariableName(name)}: ${value(token)};`);
    }
  }

  inline.push('  --text-*: initial;');
  for (const [name, token] of entries) {
    if (token.kind !== 'typography') {
      continue;
    }
    const role = tail(name, 'font.');
    const variable = `--font-${role}`;
    if (token.en !== 'inherit' && token.km !== 'inherit') {
      inline.push(`  --text-${role}: var(${variable}-size);`);
      inline.push(`  --text-${role}--line-height: var(${variable}-line-height);`);
      inline.push(`  --text-${role}--font-weight: var(${variable}-weight);`);
      if (token.letterSpacing) {
        inline.push(`  --text-${role}--letter-spacing: ${token.letterSpacing};`);
      }
      en.push(...metrics(variable, token.en));
      km.push(...metrics(variable, token.km));
    }
    if (token.small) {
      inline.push(`  --text-${role}-sm: var(${variable}-sm-size);`);
      inline.push(`  --text-${role}-sm--line-height: var(${variable}-sm-line-height);`);
      inline.push(`  --text-${role}-sm--font-weight: var(${variable}-sm-weight);`);
      en.push(...metrics(`${variable}-sm`, token.small.en));
      km.push(...metrics(`${variable}-sm`, token.small.km));
    }
  }

  return [
    '/* Generated from src/tokens.ts by `pnpm --filter @commerce/tokens generate`. Do not edit by hand. */',
    '/* Design tokens of docs/03-product-design/UI_DESIGN_SYSTEM.md (PD-005). Provisional branding (UBD-37). */',
    '',
    '@theme static {',
    ...theme,
    '}',
    '',
    '@theme inline {',
    ...inline,
    '}',
    '',
    ':root {',
    ...root,
    '}',
    '',
    '/* English metrics by default; Khmer metrics wherever the language is Khmer (PD-005 Section 3.2). */',
    ':root,',
    ':lang(en) {',
    ...en,
    '}',
    '',
    ':lang(km) {',
    ...km,
    '}',
    '',
    '@layer base {',
    '  html {',
    '    background-color: var(--color-background-default);',
    '    color: var(--color-text-primary);',
    '    font-family: var(--font-latin);',
    '    -webkit-text-size-adjust: 100%;',
    '  }',
    '',
    '  body {',
    '    font-size: var(--font-body-size);',
    '    line-height: var(--font-body-line-height);',
    '    font-weight: var(--font-body-weight);',
    '  }',
    '',
    '  /* Khmer: dedicated font; no letter spacing, capitals, or synthetic italics (PD-005 Section 3.3). */',
    '  :lang(km) {',
    '    font-family: var(--font-khmer);',
    '    letter-spacing: normal;',
    '    text-transform: none;',
    '    font-synthesis-style: none;',
    '  }',
    '',
    '  :lang(en) {',
    '    font-family: var(--font-latin);',
    '  }',
    '',
    '  :focus-visible {',
    '    outline: var(--focus-ring-width) solid var(--color-focus-ring);',
    '    outline-offset: var(--focus-ring-offset);',
    '  }',
    '',
    '  @media (prefers-reduced-motion: reduce) {',
    '    :root {',
    '      --motion-duration-fast: 0ms;',
    '      --motion-duration-base: 0ms;',
    '    }',
    '',
    '    *,',
    '    ::before,',
    '    ::after {',
    '      animation-duration: 0ms !important;',
    '      transition-duration: 0ms !important;',
    '      scroll-behavior: auto !important;',
    '    }',
    '  }',
    '}',
    '',
  ].join('\n');
}

function value(token: Token): string {
  switch (token.kind) {
    case 'color':
    case 'fontFamily':
    case 'dimension':
    case 'shadow':
    case 'duration':
    case 'easing':
      return token.value;
    case 'number':
      return String(token.value);
    default:
      throw new Error(`Token kind ${token.kind} has no single value`);
  }
}

function metrics(variable: string, type: TypeMetrics | 'inherit'): string[] {
  if (type === 'inherit') {
    return [];
  }
  return [
    `  ${variable}-size: ${type.size}px;`,
    `  ${variable}-line-height: ${type.lineHeight}px;`,
    `  ${variable}-weight: ${type.weight};`,
  ];
}
