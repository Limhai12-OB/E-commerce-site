'use client';

import { isApiError } from '@commerce/api-client';
import { useTranslations } from 'next-intl';
import { useCallback } from 'react';

export interface ProblemText {
  /** Message for the whole form; undefined when only field messages apply. */
  message: string | undefined;
  /** Correlation id to quote to support, for unexpected failures. */
  reference: string | undefined;
  /** Translated message per field name. */
  fields: Record<string, string>;
  code: string;
}

/**
 * Turns a failed request into translated text from its stable code (API_SPECIFICATION.md Section 3.6). The backend's
 * own English `detail` is never shown to customers.
 */
export function useProblemText() {
  const errors = useTranslations('Errors');
  const fieldText = useTranslations('Fields');
  return useCallback(
    (error: unknown): ProblemText => {
      if (!isApiError(error)) {
        return { message: errors('generic'), reference: undefined, fields: {}, code: 'UNKNOWN' };
      }
      const fields: Record<string, string> = {};
      for (const fieldError of error.fieldErrors) {
        const key = fieldError.field || '_';
        const code = fieldError.code as Parameters<typeof fieldText>[0];
        fields[key] = fieldText.has(code) ? fieldText(code) : fieldText('INVALID');
      }
      const retry = error.problem?.['retryAfterSeconds'];
      switch (error.code) {
        case 'NOT_VERIFIED':
          return { message: errors('notVerified'), reference: undefined, fields, code: error.code };
        case 'RATE_LIMITED':
          return {
            message:
              typeof retry === 'number'
                ? errors('rateLimited', { seconds: retry })
                : errors('rateLimitedShort'),
            reference: undefined,
            fields,
            code: error.code,
          };
        case 'VALIDATION_FAILED':
          return {
            message: fields['_'] ?? errors('fixFields'),
            reference: undefined,
            fields,
            code: error.code,
          };
        case 'SESSION_EXPIRED':
        case 'UNAUTHENTICATED':
          return {
            message: errors('sessionExpired'),
            reference: undefined,
            fields,
            code: error.code,
          };
        case 'NETWORK_UNAVAILABLE':
          return { message: errors('network'), reference: undefined, fields, code: error.code };
        default:
          return {
            message: errors('generic'),
            reference: error.correlationId,
            fields,
            code: error.code,
          };
      }
    },
    [errors, fieldText],
  );
}
