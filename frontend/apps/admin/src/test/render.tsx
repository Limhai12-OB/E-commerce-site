import { render } from '@testing-library/react';
import { NextIntlClientProvider } from 'next-intl';
import type { ReactElement, ReactNode } from 'react';

import en from '../../messages/en.json';

export const messages = { en };

/** Renders with the real message catalogs of a locale (kept on rerender). */
export function renderWithLocale(ui: ReactElement, locale: 'en' = 'en') {
  return render(ui, {
    wrapper: ({ children }: { children: ReactNode }) => (
      <NextIntlClientProvider
        locale={locale}
        messages={messages[locale]}
        timeZone="Asia/Phnom_Penh"
      >
        {children}
      </NextIntlClientProvider>
    ),
  });
}
