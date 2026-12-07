import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import axe from 'axe-core';
import { describe, expect, it, vi } from 'vitest';

import { Alert } from './Alert';
import { ConfirmDialog } from './Dialog';
import { PasswordInput } from './PasswordInput';

describe('PasswordInput', () => {
  it('is a real password field that a password manager can fill, with a toggle that does not submit', async () => {
    const onSubmit = vi.fn((event: SubmitEvent) => event.preventDefault());
    render(
      <form onSubmit={(e) => onSubmit(e.nativeEvent as SubmitEvent)}>
        <PasswordInput
          label="Password"
          showLabel="Show password"
          hideLabel="Hide password"
          autoComplete="current-password"
        />
      </form>,
    );
    const input = screen.getByLabelText('Password');
    expect(input).toHaveAttribute('type', 'password');
    expect(input).toHaveAttribute('autocomplete', 'current-password');

    await userEvent.click(input);
    await userEvent.paste('pasted passphrase');
    expect(input).toHaveValue('pasted passphrase');

    const toggle = screen.getByRole('button', { name: 'Show password' });
    expect(toggle).toHaveAttribute('aria-pressed', 'false');
    await userEvent.click(toggle);
    expect(input).toHaveAttribute('type', 'text');
    expect(screen.getByRole('button', { name: 'Hide password' })).toHaveAttribute(
      'aria-pressed',
      'true',
    );
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('has no automatically detectable accessibility violations', async () => {
    const { container } = render(
      <PasswordInput
        label="New password"
        showLabel="Show"
        hideLabel="Hide"
        autoComplete="new-password"
        error="Too short"
      />,
    );
    const results = await axe.run(container);
    expect(results.violations).toEqual([]);
  });
});

describe('Alert', () => {
  it('interrupts for errors and is polite otherwise', () => {
    render(
      <>
        <Alert tone="error">Sign-in failed</Alert>
        <Alert tone="success">Saved</Alert>
        <Alert tone="info" live="none">
          Static
        </Alert>
      </>,
    );
    expect(screen.getByRole('alert')).toHaveTextContent('Sign-in failed');
    expect(screen.getByRole('status')).toHaveTextContent('Saved');
    expect(screen.getByText('Static').closest('[role]')).toBeNull();
  });
});

describe('ConfirmDialog', () => {
  it('confirms through the form, cancels with the cancel button, and shows errors as alerts', async () => {
    const onConfirm = vi.fn();
    const onCancel = vi.fn();
    const { rerender } = render(
      <ConfirmDialog
        open
        title="Disable account?"
        confirmLabel="Disable"
        cancelLabel="Cancel"
        tone="destructive"
        onConfirm={onConfirm}
        onCancel={onCancel}
      >
        <label>
          Reason
          <input required defaultValue="Left the business" />
        </label>
      </ConfirmDialog>,
    );
    expect(
      screen.getByRole('dialog', { name: 'Disable account?', hidden: true }),
    ).toBeInTheDocument();
    await userEvent.click(screen.getByRole('button', { name: 'Disable', hidden: true }));
    expect(onConfirm).toHaveBeenCalledTimes(1);
    await userEvent.click(screen.getByRole('button', { name: 'Cancel', hidden: true }));
    expect(onCancel).toHaveBeenCalledTimes(1);

    rerender(
      <ConfirmDialog
        open
        title="Disable account?"
        confirmLabel="Disable"
        cancelLabel="Cancel"
        error="It changed meanwhile"
        onConfirm={onConfirm}
        onCancel={onCancel}
      />,
    );
    expect(screen.getByRole('alert', { hidden: true })).toHaveTextContent('It changed meanwhile');
  });

  it('renders nothing inside while closed', () => {
    render(
      <ConfirmDialog
        open={false}
        title="Hidden"
        confirmLabel="OK"
        cancelLabel="Cancel"
        onConfirm={() => {}}
        onCancel={() => {}}
      />,
    );
    expect(screen.queryByText('Hidden')).toBeNull();
  });
});
