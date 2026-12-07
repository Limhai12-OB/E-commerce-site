import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import axe from 'axe-core';
import { describe, expect, it } from 'vitest';

import { TextInput } from './TextInput';

describe('TextInput', () => {
  it('has a visible label associated with the field', () => {
    render(<TextInput label="Phone number" type="tel" autoComplete="tel" />);
    const input = screen.getByLabelText('Phone number');
    expect(input).toHaveAttribute('type', 'tel');
    expect(input).toHaveAttribute('autocomplete', 'tel');
    expect(screen.getByText('Phone number').tagName).toBe('LABEL');
  });

  it('associates hint and error text and marks the field invalid', () => {
    render(
      <TextInput
        label="Email"
        hint="We send the order confirmation here."
        error="Enter a valid email address."
      />,
    );
    const input = screen.getByLabelText('Email');
    expect(input).toHaveAttribute('aria-invalid', 'true');
    expect(input).toHaveAccessibleDescription(
      'We send the order confirmation here. Enter a valid email address.',
    );
    expect(input).toHaveClass('border-status-error');
  });

  it('is not marked invalid without an error', () => {
    render(<TextInput label="Name" />);
    expect(screen.getByLabelText('Name')).not.toHaveAttribute('aria-invalid');
  });

  it('accepts keyboard input, including Khmer text', async () => {
    const user = userEvent.setup();
    render(<TextInput label="Name" />);
    const input = screen.getByLabelText('Name');
    await user.tab();
    expect(input).toHaveFocus();
    await user.keyboard('ស្ត្រី');
    expect(input).toHaveValue('ស្ត្រី');
  });

  it('supports disabled and read-only states', async () => {
    const user = userEvent.setup();
    render(
      <>
        <TextInput label="Disabled field" disabled defaultValue="x" />
        <TextInput label="Read-only field" readOnly defaultValue="y" />
      </>,
    );
    expect(screen.getByLabelText('Disabled field')).toBeDisabled();
    const readOnly = screen.getByLabelText('Read-only field');
    await user.type(readOnly, 'z');
    expect(readOnly).toHaveValue('y');
    expect(readOnly).toHaveClass('bg-surface-sunken');
  });

  it('uses minimum heights so Khmer text never clips', () => {
    render(
      <>
        <TextInput label="Storefront" />
        <TextInput label="Dashboard" size="sm" />
      </>,
    );
    expect(screen.getByLabelText('Storefront')).toHaveClass('min-h-control-md');
    expect(screen.getByLabelText('Dashboard')).toHaveClass('min-h-control-sm');
    expect(screen.getByLabelText('Storefront').className).not.toMatch(/(^|\s)h-/);
  });

  it('has no detectable accessibility violations', async () => {
    const { container } = render(
      <main>
        <TextInput label="Name" hint="As on your ID" />
        <TextInput label="Email" error="Enter a valid email address." />
      </main>,
    );
    const results = await axe.run(container);
    expect(results.violations).toEqual([]);
  });
});
