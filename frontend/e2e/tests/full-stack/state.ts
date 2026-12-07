import { existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname } from 'node:path';

import { required, type StaffCredentials } from './support';

/**
 * Accounts shared by the full-stack files of one run (they run in one worker, in file order). The file lives under
 * test-results (ignored by Git) and holds only throwaway values of this run's fresh database.
 */
const FILE = new URL('../../test-results/.e2e-state.json', import.meta.url).pathname;

export interface E2eState {
  owner: StaffCredentials;
  admin: StaffCredentials;
  /** Staff created during the run that later files use. */
  others?: Record<string, StaffCredentials>;
}

export function loadState(): E2eState {
  if (existsSync(FILE)) {
    return JSON.parse(readFileSync(FILE, 'utf8')) as E2eState;
  }
  return {
    owner: { email: required('E2E_OWNER_EMAIL'), password: required('E2E_OWNER_PASSWORD') },
    admin: { email: required('E2E_ADMIN_EMAIL'), password: required('E2E_ADMIN_PASSWORD') },
  };
}

export function saveState(state: E2eState): void {
  mkdirSync(dirname(FILE), { recursive: true });
  writeFileSync(FILE, JSON.stringify(state), { mode: 0o600 });
}
