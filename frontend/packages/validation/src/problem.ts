import { z } from 'zod';

/**
 * RFC 9457 problem document in the shape of docs/07-api/API_SPECIFICATION.md Section 3.6. Unknown members are kept
 * (`loose`) because domain problems add their own, for example `currentState`.
 */
export const fieldErrorSchema = z.looseObject({
  field: z.string(),
  code: z.string(),
  params: z.record(z.string(), z.unknown()).optional(),
});

export const problemDetailsSchema = z.looseObject({
  type: z.string().default('about:blank'),
  title: z.string().optional(),
  status: z.number().int().min(100).max(599),
  detail: z.string().optional(),
  instance: z.string().optional(),
  code: z.string().regex(/^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$/),
  correlationId: z.string().optional(),
  errors: z.array(fieldErrorSchema).optional(),
});

export type FieldError = z.infer<typeof fieldErrorSchema>;
export type ProblemDetails = z.infer<typeof problemDetailsSchema>;
