'use client';

import { Alert } from '@commerce/ui';
import { useTranslations } from 'next-intl';

import type { ProblemText } from '@/lib/problems';

/** The form-level result of a failed request, with a support reference for unexpected failures. */
export function FormProblem({ problem }: { problem: ProblemText | null }) {
  const t = useTranslations('Errors');
  if (!problem?.message) {
    return null;
  }
  return (
    <Alert tone="error">
      {problem.message}
      {problem.reference ? (
        <span className="mt-1 block text-small text-text-secondary">
          {t('reference', { id: problem.reference })}
        </span>
      ) : null}
    </Alert>
  );
}
