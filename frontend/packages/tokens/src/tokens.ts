/**
 * The 104 design tokens of docs/03-product-design/UI_DESIGN_SYSTEM.md (PD-005), keyed by their documented names.
 * This file is the single source: `pnpm generate` writes css/theme.css from it, and tokens.test.ts checks it against
 * the design document. Branding is provisional pending UBD-37; change values only through PD-005.
 */

export interface TypeMetrics {
  /** CSS pixels */
  readonly size: number;
  /** CSS pixels, absolute */
  readonly lineHeight: number;
  readonly weight: number;
}

export type Token =
  | { readonly kind: 'color'; readonly value: string }
  | { readonly kind: 'fontFamily'; readonly value: string }
  | {
      readonly kind: 'typography';
      readonly en: TypeMetrics | 'inherit';
      readonly km: TypeMetrics | 'inherit';
      readonly small?: { readonly en: TypeMetrics; readonly km: TypeMetrics };
      readonly tabular?: boolean;
      readonly letterSpacing?: string;
      readonly latinOnly?: boolean;
    }
  | { readonly kind: 'dimension'; readonly value: string }
  | {
      readonly kind: 'grid';
      readonly columns: number;
      readonly gutter: string;
      readonly margin: string;
      readonly wideMargin?: string;
    }
  | { readonly kind: 'shadow'; readonly value: string }
  | { readonly kind: 'duration'; readonly value: string }
  | { readonly kind: 'easing'; readonly value: string }
  | { readonly kind: 'number'; readonly value: number };

const m = (size: number, lineHeight: number, weight: number): TypeMetrics => ({
  size,
  lineHeight,
  weight,
});
const color = (value: string) => ({ kind: 'color', value }) as const satisfies Token;
const dim = (value: string) => ({ kind: 'dimension', value }) as const satisfies Token;

/** Text colour #18212B as RGB, used for shadows ("text colour at N percent"). */
const TEXT_RGB = '24 33 43';

export const tokens = {
  // 3.1 Font families
  'font.family.latin': {
    kind: 'fontFamily',
    value: '"Inter", system-ui, -apple-system, "Segoe UI", Roboto, sans-serif',
  },
  'font.family.khmer': {
    kind: 'fontFamily',
    value: '"Noto Sans Khmer", "Inter", "Khmer UI", "Khmer Sangam MN", sans-serif',
  },
  'font.family.mono': {
    kind: 'fontFamily',
    value: 'ui-monospace, "SF Mono", Menlo, Consolas, monospace',
  },

  // 3.2 Type scale (English and Khmer metrics differ)
  'font.display': { kind: 'typography', en: m(32, 40, 700), km: m(30, 50, 700) },
  'font.heading.page': { kind: 'typography', en: m(28, 36, 700), km: m(26, 44, 700) },
  'font.heading.section': { kind: 'typography', en: m(22, 30, 600), km: m(21, 36, 600) },
  'font.heading.subsection': { kind: 'typography', en: m(18, 26, 600), km: m(18, 30, 600) },
  'font.body': { kind: 'typography', en: m(16, 24, 400), km: m(16, 28, 400) },
  'font.body-strong': { kind: 'typography', en: m(16, 24, 600), km: m(16, 28, 600) },
  'font.small': { kind: 'typography', en: m(14, 20, 400), km: m(14, 24, 400) },
  'font.label': { kind: 'typography', en: m(14, 20, 500), km: m(15, 24, 500) },
  'font.caption': { kind: 'typography', en: m(12, 16, 400), km: m(14, 22, 400) },
  'font.table': { kind: 'typography', en: m(14, 20, 400), km: m(14, 24, 400) },
  'font.button': {
    kind: 'typography',
    en: m(16, 24, 600),
    km: m(16, 26, 600),
    small: { en: m(14, 20, 600), km: m(15, 24, 600) },
  },
  'font.price': { kind: 'typography', en: m(20, 28, 700), km: m(20, 28, 700), tabular: true },
  'font.numeric': { kind: 'typography', en: 'inherit', km: 'inherit', tabular: true },
  'font.code': {
    kind: 'typography',
    en: m(20, 28, 600),
    km: m(20, 28, 600),
    tabular: true,
    letterSpacing: '0.08em',
    latinOnly: true,
  },

  // 4.1 Colours
  'color.brand.primary': color('#0B5E7E'),
  'color.brand.primary-hover': color('#084A63'),
  'color.brand.primary-subtle': color('#E6F2F6'),
  'color.brand.secondary': color('#2F3B48'),
  'color.background.default': color('#F6F7F9'),
  'color.surface.default': color('#FFFFFF'),
  'color.surface.elevated': color('#FFFFFF'),
  'color.surface.sunken': color('#EEF1F4'),
  'color.text.primary': color('#18212B'),
  'color.text.secondary': color('#46525F'),
  'color.text.muted': color('#5F6B78'),
  'color.text.on-brand': color('#FFFFFF'),
  'color.text.disabled': color('#8C96A0'),
  'color.text.link': color('#0B5E7E'),
  'color.border.default': color('#D3D9DF'),
  'color.border.strong': color('#7A8691'),
  'color.focus.ring': color('#1A73C7'),
  'color.status.success': color('#1B7340'),
  'color.status.success-subtle': color('#E8F5EC'),
  'color.status.warning': color('#8A5300'),
  'color.status.warning-subtle': color('#FDF3E1'),
  'color.status.error': color('#B3261E'),
  'color.status.error-subtle': color('#FCEBEA'),
  'color.status.info': color('#1B5EA8'),
  'color.status.info-subtle': color('#E8F0FA'),
  'color.status.neutral': color('#46525F'),
  'color.status.neutral-subtle': color('#EEF1F4'),
  'color.disabled.surface': color('#EEF1F4'),
  'color.overlay.scrim': color('#18212B'),

  // 5.1 Spacing (4 px base)
  'space.0': dim('0px'),
  'space.1': dim('4px'),
  'space.2': dim('8px'),
  'space.3': dim('12px'),
  'space.4': dim('16px'),
  'space.5': dim('20px'),
  'space.6': dim('24px'),
  'space.8': dim('32px'),
  'space.10': dim('40px'),
  'space.12': dim('48px'),
  'space.16': dim('64px'),

  // 5.2 Breakpoints (minimum widths)
  'breakpoint.xs': dim('0px'),
  'breakpoint.sm': dim('375px'),
  'breakpoint.md': dim('600px'),
  'breakpoint.lg': dim('1024px'),
  'breakpoint.xl': dim('1440px'),

  // 5.3 Grid and containers
  'layout.grid.columns-mobile': { kind: 'grid', columns: 4, gutter: '16px', margin: '16px' },
  'layout.grid.columns-tablet': { kind: 'grid', columns: 8, gutter: '24px', margin: '24px' },
  'layout.grid.columns-desktop': {
    kind: 'grid',
    columns: 12,
    gutter: '24px',
    margin: '32px',
    wideMargin: '40px',
  },
  'layout.container.storefront': dim('1280px'),
  'layout.container.reading': dim('720px'),
  'layout.container.admin': dim('1600px'),
  'layout.container.admin-form': dim('840px'),

  // 5.4 Component sizes
  'size.header.storefront-mobile': dim('56px'),
  'size.header.storefront-desktop': dim('72px'),
  'size.header.admin': dim('56px'),
  'size.sidebar.expanded': dim('248px'),
  'size.sidebar.collapsed': dim('64px'),
  'size.control.lg': dim('48px'),
  'size.control.md': dim('44px'),
  'size.control.sm': dim('36px'),
  'size.control.xs': dim('32px'),
  'size.touch.min': dim('44px'),
  'size.icon.sm': dim('16px'),
  'size.icon.md': dim('20px'),
  'size.icon.lg': dim('24px'),
  'size.table.row': dim('44px'),
  'size.table.row-compact': dim('36px'),

  // 6 Shape and elevation
  'radius.none': dim('0px'),
  'radius.sm': dim('4px'),
  'radius.md': dim('8px'),
  'radius.lg': dim('12px'),
  'radius.full': dim('9999px'),
  'border.width.default': dim('1px'),
  'border.width.strong': dim('2px'),
  'focus.ring.width': dim('2px'),
  'focus.ring.offset': dim('2px'),
  'shadow.none': { kind: 'shadow', value: 'none' },
  'shadow.sm': { kind: 'shadow', value: `0 1px 2px rgb(${TEXT_RGB} / 0.08)` },
  'shadow.md': { kind: 'shadow', value: `0 4px 12px rgb(${TEXT_RGB} / 0.12)` },
  'shadow.lg': { kind: 'shadow', value: `0 12px 32px rgb(${TEXT_RGB} / 0.18)` },
  'motion.duration.fast': { kind: 'duration', value: '120ms' },
  'motion.duration.base': { kind: 'duration', value: '200ms' },
  'motion.easing.standard': { kind: 'easing', value: 'cubic-bezier(0.2, 0, 0, 1)' },
  'z.header': { kind: 'number', value: 100 },
  'z.drawer': { kind: 'number', value: 200 },
  'z.dialog': { kind: 'number', value: 300 },
  'z.toast': { kind: 'number', value: 400 },
} as const satisfies Record<string, Token>;

export type TokenName = keyof typeof tokens;

export const tokenNames = Object.keys(tokens) as TokenName[];

/** CSS custom property for a token, e.g. `color.brand.primary` becomes `--color-brand-primary`. */
export function cssVariableName(name: TokenName): string {
  return `--${name.replace(/\./g, '-')}`;
}
