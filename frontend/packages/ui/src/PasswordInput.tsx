'use client';

import { useState } from 'react';

import { TextInput, type TextInputProps } from './TextInput';

export interface PasswordInputProps extends Omit<TextInputProps, 'type'> {
  /** Accessible names of the visibility toggle, in the page language. */
  showLabel: string;
  hideLabel: string;
  /** `current-password` for sign-in, `new-password` for registration and changes (password managers rely on it). */
  autoComplete: 'current-password' | 'new-password';
}

/**
 * Password field with a visibility toggle (NFR-ACC-013). A real `<input type="password">` so that password managers
 * and paste work; the toggle is a separate button that does not submit the form, and the value never leaves the field.
 */
export function PasswordInput({
  showLabel,
  hideLabel,
  autoComplete,
  ...props
}: PasswordInputProps) {
  const [visible, setVisible] = useState(false);
  return (
    <div className="relative">
      <TextInput
        {...props}
        type={visible ? 'text' : 'password'}
        autoComplete={autoComplete}
        autoCapitalize="none"
        autoCorrect="off"
        spellCheck={false}
        className="pe-24"
      />
      <button
        type="button"
        onClick={() => setVisible((value) => !value)}
        aria-pressed={visible}
        className="absolute end-1 top-8 inline-flex min-h-touch-min items-center rounded-md px-3 text-label text-brand-primary hover:bg-brand-primary-subtle"
      >
        {visible ? hideLabel : showLabel}
      </button>
    </div>
  );
}
