import type { ApprovalView } from '@commerce/api-client';
import { ApiError } from '@commerce/api-client';
import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { renderWithLocale } from '@/test/render';

import { ApprovalActions } from './ApprovalActions';

const router = vi.hoisted(() => ({ replace: vi.fn(), refresh: vi.fn(), push: vi.fn() }));
vi.mock('next/navigation', () => ({ useRouter: () => router }));
const api = vi.hoisted(() => ({ decide: vi.fn(), execute: vi.fn(), withdraw: vi.fn() }));
vi.mock('@/lib/api', () => ({ admin: api }));

function request(
  state: ApprovalView['state'],
  allowed: Partial<ApprovalView['allowedActions']>,
): ApprovalView {
  return {
    id: '00000000-0000-0000-0000-000000000001',
    operationType: 'ACCESS_GRANT',
    subjectType: 'STAFF',
    subjectId: '00000000-0000-0000-0000-000000000002',
    proposal: {},
    reason: 'New team member',
    state,
    requestedBy: { id: 'r', name: 'Requester' },
    requestedAt: '2026-12-07T01:00:00Z',
    decidedBy: null,
    decidedAt: null,
    decisionReason: null,
    executedBy: null,
    executedAt: null,
    distinctExecutorRequired: true,
    version: 3,
    allowedActions: { approve: false, reject: false, execute: false, withdraw: false, ...allowed },
  };
}

beforeEach(() => vi.clearAllMocks());

describe('approval actions', () => {
  it('shows only the actions the server allows', () => {
    renderWithLocale(
      <ApprovalActions request={request('PENDING', { approve: true, reject: true })} />,
    );
    expect(screen.getByRole('button', { name: 'Approve' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Reject' })).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Carry out' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Withdraw' })).not.toBeInTheDocument();
  });

  it('explains why there is nothing to do (for example, the requester)', () => {
    renderWithLocale(<ApprovalActions request={request('PENDING', {})} />);
    expect(screen.queryByRole('button')).not.toBeInTheDocument();
    expect(screen.getByTestId('no-actions')).toHaveTextContent(
      'you cannot decide on your own request',
    );
  });

  it('offers only execution after approval, with the version as precondition', async () => {
    api.execute.mockResolvedValue({});
    const user = userEvent.setup();
    renderWithLocale(<ApprovalActions request={request('APPROVED', { execute: true })} />);
    await user.click(screen.getByRole('button', { name: 'Carry out' }));
    const dialog = screen.getByRole('dialog', { name: 'Carry out this request?' });
    expect(dialog).toHaveTextContent('if the situation is still the same');
    await user.click(screen.getAllByRole('button', { name: 'Carry out' }).at(-1)!);
    expect(api.execute).toHaveBeenCalledWith('00000000-0000-0000-0000-000000000001', 3);
    expect(await screen.findByText('The change was carried out.')).toBeInTheDocument();
  });

  it('requires a reason to reject', async () => {
    const user = userEvent.setup();
    renderWithLocale(<ApprovalActions request={request('PENDING', { reject: true })} />);
    await user.click(screen.getByRole('button', { name: 'Reject' }));
    expect(screen.getByLabelText(/Reason for rejecting/)).toBeRequired();
  });

  it('reloads with an explanation when the request changed meanwhile', async () => {
    api.decide.mockRejectedValue(
      new ApiError(
        'problem',
        'x',
        412,
        { type: 'about:blank', title: 'x', status: 412, code: 'VERSION_CONFLICT' },
        undefined,
      ),
    );
    const user = userEvent.setup();
    renderWithLocale(<ApprovalActions request={request('PENDING', { approve: true })} />);
    await user.click(screen.getByRole('button', { name: 'Approve' }));
    await user.click(screen.getAllByRole('button', { name: 'Approve' }).at(-1)!);
    expect(await screen.findByText(/This request changed meanwhile/)).toBeInTheDocument();
    expect(router.refresh).toHaveBeenCalled();
  });
});
