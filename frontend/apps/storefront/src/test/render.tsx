import { render } from '@testing-library/react';
import { NextIntlClientProvider } from 'next-intl';
import type { ReactElement } from 'react';

import en from '../../messages/en.json';
import km from '../../messages/km.json';

export const messages = { en, km };

/** Renders with the real message catalogs of a locale. */
export function renderWithLocale(ui: ReactElement, locale: 'km' | 'en' = 'km') {
  return render(
    <NextIntlClientProvider locale={locale} messages={messages[locale]} timeZone="Asia/Phnom_Penh">
      {ui}
    </NextIntlClientProvider>,
  );
}
