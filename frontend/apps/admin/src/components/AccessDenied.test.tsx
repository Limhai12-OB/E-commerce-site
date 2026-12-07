import { screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import { renderWithLocale } from '@/test/render';

import { AccessDenied } from './AccessDenied';

describe('access denied', () => {
  it('says access is denied without revealing the page, and links home', () => {
    renderWithLocale(<AccessDenied />);
    expect(screen.getByRole('heading', { name: 'Access denied' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Go to the dashboard overview' })).toHaveAttribute(
      'href',
      '/',
    );
  });
});
