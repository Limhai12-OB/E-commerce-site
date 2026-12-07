import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import axe from 'axe-core';
import { describe, expect, it, vi } from 'vitest';

import { Button } from './Button';

describe('Button', () => {
  it('is a native button that activates with click, Enter, and Space', async () => {
    const user = userEvent.setup();
    const onClick = vi.fn();
    render(<Button onClick={onClick}>Place order</Button>);
    const button = screen.getByRole('button', { name: 'Place order' });
    expect(button).toHaveAttribute('type', 'button');

    await user.click(button);
    button.focus();
    await user.keyboard('{Enter}');
    await user.keyboard(' ');
    expect(onClick).toHaveBeenCalledTimes(3);
  });

  it('applies the documented variants and sizes', () => {
    render(
      <>
        <Button>Primary</Button>
        <Button variant="secondary" size="lg">
          Secondary
        </Button>
        <Button variant="tertiary" size="sm">
          Tertiary
        </Button>
        <Button variant="destructive">Remove item</Button>
      </>,
    );
    expect(screen.getByRole('button', { name: 'Primary' })).toHaveClass(
      'bg-brand-primary',
      'min-h-control-md',
    );
    expect(screen.getByRole('button', { name: 'Secondary' })).toHaveClass(
      'border-brand-primary',
      'min-h-control-lg',
    );
    expect(screen.getByRole('button', { name: 'Tertiary' })).toHaveClass(
      'text-brand-primary',
      'min-h-control-sm',
    );
    expect(screen.getByRole('button', { name: 'Remove item' })).toHaveClass('bg-status-error');
  });

  it('cannot be activated while loading, stays focusable, and announces progress', async () => {
    const user = userEvent.setup();
    const onClick = vi.fn();
    render(
      <Button loading loadingLabel="Placing order" onClick={onClick}>
        Place order
      </Button>,
    );
    const button = screen.getByRole('button');
    expect(button).toHaveAttribute('aria-busy', 'true');
    expect(button).toHaveAttribute('aria-disabled', 'true');
    expect(button).not.toBeDisabled();

    await user.click(button);
    button.focus();
    await user.keyboard('{Enter}');
    expect(onClick).not.toHaveBeenCalled();
    expect(button).toHaveFocus();
    expect(screen.getByRole('status')).toHaveTextContent('Placing order');
  });

  it('is disabled natively and shows the reason as associated text', async () => {
    const user = userEvent.setup();
    const onClick = vi.fn();
    render(
      <Button disabled disabledReason="Choose a size first" onClick={onClick}>
        Add to cart
      </Button>,
    );
    const button = screen.getByRole('button', { name: 'Add to cart' });
    expect(button).toBeDisabled();
    expect(button).toHaveAccessibleDescription('Choose a size first');
    await user.click(button);
    expect(onClick).not.toHaveBeenCalled();
  });

  it('submits forms only when asked to', () => {
    render(<Button type="submit">Save</Button>);
    expect(screen.getByRole('button', { name: 'Save' })).toHaveAttribute('type', 'submit');
  });

  it('has no detectable accessibility violations', async () => {
    const { container } = render(
      <main>
        <Button>Continue</Button>
        <Button loading loadingLabel="Saving">
          Save
        </Button>
        <Button disabled disabledReason="Nothing to save">
          Save changes
        </Button>
      </main>,
    );
    const results = await axe.run(container);
    expect(results.violations).toEqual([]);
  });
});
