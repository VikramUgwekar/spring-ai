import { HttpErrorResponse } from '@angular/common/http';

/** Turns a Spring `ProblemDetail` response into a message that can be shown in the UI. */
export function errorText(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const problem = error.error as { detail?: string; title?: string } | string | null;
    if (typeof problem === 'string' && problem.length > 0) {
      return problem;
    }
    if (problem && typeof problem === 'object') {
      return problem.detail ?? problem.title ?? error.message;
    }
    return error.message;
  }
  if (error instanceof Error) {
    return error.message;
  }
  return 'Unexpected error';
}
