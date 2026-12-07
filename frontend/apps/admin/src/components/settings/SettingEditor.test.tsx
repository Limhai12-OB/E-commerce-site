import type { SettingView } from '@commerce/api-client';
import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { renderWithLocale } from '@/test/render';

import { SettingEditor } from './SettingEditor';

const router = vi.hoisted(() => ({ refresh: vi.fn() }));
vi.mock('next/navigation', () => ({ useRouter: () => router }));
const api = vi.hoisted(() => ({ updateSetting: vi.fn() }));
vi.mock('@/lib/api', () => ({ admin: api }));

function setting(schema: string, value: unknown = null): SettingView {
  return {
    key: 'business.contact_channels',
    value,
    status: value ? 'SET' : 'NOT_SET',
    schema,
    visibility: 'PUBLIC',
    editable: true,
    approvalRequired: false,
    dependency: null,
    requirement: null,
    description: 'd',
    updatedBy: null,
    updatedAt: null,
    version: 4,
  };
}

beforeEach(() => vi.clearAllMocks());

describe('setting editor', () => {
  it('points at invalid contact channels before sending anything', async () => {
    const user = userEvent.setup();
    renderWithLocale(<SettingEditor setting={setting('contact-channels-v1')} />);
    await user.type(screen.getByLabelText('Contact'), '123');
    await user.click(screen.getByRole('button', { name: 'Save' }));
    expect(api.updateSetting).not.toHaveBeenCalled();
    expect(
      screen.getByText('Enter a Cambodian phone number, for example 012 345 678.'),
    ).toBeInTheDocument();
    expect(screen.getAllByText('This field is required.')).toHaveLength(2);
  });

  it('sends a valid value with the version it was read at', async () => {
    api.updateSetting.mockResolvedValue({});
    const user = userEvent.setup();
    renderWithLocale(
      <SettingEditor
        setting={{ ...setting('positive-hours-v1'), key: 'pickup.waiting_level_hours' }}
      />,
    );
    await user.type(screen.getByLabelText('Hours'), '48');
    await user.click(screen.getByRole('button', { name: 'Save' }));
    expect(api.updateSetting).toHaveBeenCalledWith('pickup.waiting_level_hours', 4, 48);
    expect(await screen.findByText('The setting was saved.')).toBeInTheDocument();
  });

  it('asks before clearing a value', async () => {
    const user = userEvent.setup();
    renderWithLocale(
      <SettingEditor
        setting={{ ...setting('positive-hours-v1', 24), key: 'pickup.waiting_level_hours' }}
      />,
    );
    await user.click(screen.getByRole('button', { name: 'Clear value' }));
    expect(screen.getByRole('dialog', { name: 'Clear this setting?' })).toBeInTheDocument();
    expect(api.updateSetting).not.toHaveBeenCalled();
  });
});
