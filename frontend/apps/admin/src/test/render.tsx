import { render } from '@testing-library/react';
import { NextIntlClientProvider } from 'next-intl';
import type { ReactElement } from 'react';

import en from '../../messages/en.json';

export const messages = { en };

/** Renders with the real message catalogs of a locale. */
export function renderWithLocale(ui: ReactElement, locale: 'en' = 'en') {
  return render(
    <NextIntlClientProvider locale={locale} messages={messages[locale]} timeZone="Asia/Phnom_Penh">
      {ui}
    </NextIntlClientProvider>,
  );
}
