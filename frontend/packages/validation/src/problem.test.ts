import { describe, expect, it } from 'vitest';

import { problemDetailsSchema } from './problem';

describe('problemDetailsSchema', () => {
  it('accepts the documented problem shape and keeps extra members', () => {
    const parsed = problemDetailsSchema.parse({
      type: 'urn:commerce:problem:invalid-state',
      title: 'Conflict',
      status: 409,
      code: 'INVALID_STATE',
      correlationId: 'abc-12345678',
      currentState: 'OUT_FOR_DELIVERY',
    });
    expect(parsed.code).toBe('INVALID_STATE');
    expect(parsed['currentState']).toBe('OUT_FOR_DELIVERY');
  });

  it('accepts field errors', () => {
    const parsed = problemDetailsSchema.parse({
      status: 400,
      code: 'VALIDATION_FAILED',
      errors: [
        { field: 'lines[1].quantity', code: 'INSUFFICIENT_STOCK', params: { available: 1 } },
      ],
    });
    expect(parsed.errors?.[0]?.field).toBe('lines[1].quantity');
    expect(parsed.type).toBe('about:blank');
  });

  it('rejects documents without a stable code', () => {
    expect(problemDetailsSchema.safeParse({ status: 500 }).success).toBe(false);
    expect(problemDetailsSchema.safeParse({ status: 500, code: 'not-a-code' }).success).toBe(false);
  });
});
