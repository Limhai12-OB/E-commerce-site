import { describe, expect, it } from 'vitest';

import {
  checkChannels,
  checkHours,
  checkLocalized,
  checkPolicyLinks,
  isCambodianPhone,
  isHttpsUrl,
  policyLinksValue,
  type FieldErrors,
} from './settings';

describe('setting validation (mirrors the backend)', () => {
  it('requires both languages and limits length', () => {
    const errors: FieldErrors = {};
    checkLocalized('value', { km: '', en: 'x'.repeat(101) }, 100, errors);
    expect(errors).toEqual({ 'value.km': 'REQUIRED', 'value.en': 'TOO_LONG' });
    const ok: FieldErrors = {};
    checkLocalized('value', { km: 'ហាង', en: 'Shop' }, 100, ok);
    expect(ok).toEqual({});
  });

  it('accepts Cambodian phone numbers only', () => {
    expect(isCambodianPhone('012 345 678')).toBe(true);
    expect(isCambodianPhone('+855 12 345 678')).toBe(true);
    expect(isCambodianPhone('+855 012 345 678')).toBe(true);
    expect(isCambodianPhone('+1 202 555 0100')).toBe(false);
    expect(isCambodianPhone('12345')).toBe(false);
  });

  it('accepts only https addresses without credentials', () => {
    expect(isHttpsUrl('https://example.test/terms')).toBe(true);
    expect(isHttpsUrl('http://example.test')).toBe(false);
    expect(isHttpsUrl('https://user:pw@example.test')).toBe(false);
    expect(isHttpsUrl('javascript:alert(1)')).toBe(false);
  });

  it('checks each contact channel by type, and the count', () => {
    expect(checkChannels([])).toEqual({ value: 'REQUIRED' });
    const errors = checkChannels([
      { type: 'PHONE', value: '999', label: { km: 'ទូរស័ព្ទ', en: 'Phone' } },
      { type: 'EMAIL', value: 'not-an-email', label: { km: '', en: 'Email' } },
      { type: 'URL', value: 'http://insecure.test', label: { km: 'x', en: 'y' } },
    ]);
    expect(errors).toEqual({
      'value[0].value': 'PHONE_INVALID',
      'value[1].value': 'EMAIL_INVALID',
      'value[1].label.km': 'REQUIRED',
      'value[2].value': 'HTTPS_URL_REQUIRED',
    });
    const many = Array.from({ length: 11 }, () => ({
      type: 'EMAIL' as const,
      value: 'a@b.test',
      label: { km: 'x', en: 'y' },
    }));
    expect(checkChannels(many)['value']).toBe('TOO_MANY');
  });

  it('requires at least one policy link, and both languages for each one entered', () => {
    expect(checkPolicyLinks({})).toEqual({ value: 'REQUIRED' });
    expect(checkPolicyLinks({ terms: { km: 'https://x.test/km', en: '' } })).toEqual({
      'value.terms.en': 'HTTPS_URL_REQUIRED',
    });
    expect(
      checkPolicyLinks({
        terms: { km: 'https://x.test/km', en: 'https://x.test/en' },
        privacy: { km: '', en: '' },
      }),
    ).toEqual({});
    expect(
      policyLinksValue({
        terms: { km: ' https://x.test/km ', en: 'https://x.test/en' },
        privacy: { km: '', en: '' },
      }),
    ).toEqual({
      terms: { km: 'https://x.test/km', en: 'https://x.test/en' },
    });
  });

  it('accepts whole hours from 1 to 8760', () => {
    expect(checkHours('24')).toEqual({});
    for (const bad of ['0', '8761', '1.5', '-3', 'abc', '']) {
      expect(checkHours(bad)).toEqual({ value: 'OUT_OF_RANGE' });
    }
  });
});
