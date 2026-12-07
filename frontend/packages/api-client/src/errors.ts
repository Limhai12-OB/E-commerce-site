import type { FieldError, ProblemDetails } from '@commerce/validation';

/**
 * Why a request failed:
 * - `problem`: the server answered with an RFC 9457 problem document (see `problem`).
 * - `http`: the server answered with an error status but no valid problem document.
 * - `network`: no response arrived (offline, DNS, connection reset).
 * - `aborted`: the caller cancelled the request through its AbortSignal.
 * - `invalid-response`: a success status with a body that is not the expected JSON.
 */
export type ApiErrorKind = 'problem' | 'http' | 'network' | 'aborted' | 'invalid-response';

export class ApiError extends Error {
  override readonly name = 'ApiError';

  constructor(
    readonly kind: ApiErrorKind,
    message: string,
    readonly status: number | undefined,
    readonly problem: ProblemDetails | undefined,
    /** Correlation id of the request (from the problem document or the response header). */
    readonly correlationId: string | undefined,
    options?: { cause?: unknown },
  ) {
    super(message, options);
  }

  /** Stable error code: the problem's `code`, or a client-side code for the other kinds. */
  get code(): string {
    if (this.problem) {
      return this.problem.code;
    }
    switch (this.kind) {
      case 'network':
        return 'NETWORK_UNAVAILABLE';
      case 'aborted':
        return 'REQUEST_ABORTED';
      case 'invalid-response':
        return 'INVALID_RESPONSE';
      default:
        return 'REQUEST_FAILED';
    }
  }

  /** Field errors of a VALIDATION_FAILED problem; empty otherwise. */
  get fieldErrors(): readonly FieldError[] {
    return this.problem?.errors ?? [];
  }
}

export function isApiError(error: unknown): error is ApiError {
  return error instanceof ApiError;
}
