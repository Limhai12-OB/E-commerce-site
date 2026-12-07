import { z } from 'zod';

/** Storefront languages (FR-LOC-001, FR-LOC-002). Khmer is the default. */
export const storefrontLocales = ['km', 'en'] as const;
export const defaultStorefrontLocale = 'km' satisfies StorefrontLocale;
export const storefrontLocaleSchema = z.enum(storefrontLocales);
export type StorefrontLocale = z.infer<typeof storefrontLocaleSchema>;
