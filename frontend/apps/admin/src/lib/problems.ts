'use client';

import { isApiError } from '@commerce/api-client';
import { useTranslations } from 'next-intl';
import { useCallback } from 'react';

export interface ProblemText {
  message: string | undefined;
  reference: string | undefined;
  fields: Record<string, string>;
  code: string;
  status: number | undefined;
}

/** Text for a failed request from its stable code; the backend's own wording is not relied on. */
export function useProblemText() {
  const errors = useTranslations('Errors');
  const fieldText = useTranslations('Fields');
  return useCallback(
    (error: unknown): ProblemText => {
      if (!isApiError(error)) {
        return {
          message: errors('generic'),
          reference: undefined,
          fields: {},
          code: 'UNKNOWN',
          status: undefined,
        };
      }
      const fields: Record<string, string> = {};
      for (const fieldError of error.fieldErrors) {
        const code = fieldError.code as Parameters<typeof fieldText>[0];
        fields[fieldError.field || '_'] = fieldText.has(code)
          ? fieldText(code)
          : fieldText('INVALID');
      }
      const code = error.code as Parameters<typeof errors>[0];
      const retry = error.problem?.['retryAfterSeconds'];
      let message: string;
      if (error.code === 'RATE_LIMITED' && typeof retry === 'number') {
        message = errors('RATE_LIMITED_SECONDS', { seconds: retry });
      } else if (error.code === 'VALIDATION_FAILED') {
        message = fields['_'] ?? errors('VALIDATION_FAILED');
      } else if (errors.has(code)) {
        message = errors(code);
      } else {
        message = errors('generic');
      }
      const known = error.code !== 'INTERNAL_ERROR' && errors.has(code);
      return {
        message,
        reference: known ? undefined : error.correlationId,
        fields,
        code: error.code,
        status: error.status,
      };
    },
    [errors, fieldText],
  );
}
