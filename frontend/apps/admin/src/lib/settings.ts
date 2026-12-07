/**
 * Client-side checks of the four setting formats, mirroring the backend's SettingValidator so the form can point at
 * the field before sending. The backend validates again and is authoritative.
 */
export type Localized = { km: string; en: string };
export type Channel = { type: 'PHONE' | 'EMAIL' | 'URL'; value: string; label: Localized };
export const POLICY_KEYS = ['terms', 'privacy', 'delivery', 'returns'] as const;
export type PolicyKey = (typeof POLICY_KEYS)[number];
export type PolicyLinks = Partial<Record<PolicyKey, Localized>>;

export type FieldErrors = Record<string, string>;

const blank = (v: string | undefined) => !v || v.trim() === '';
const length = (v: string) => [...v.normalize('NFC').trim()].length;

export function isHttpsUrl(value: string): boolean {
  try {
    const url = new URL(value.trim());
    return url.protocol === 'https:' && url.hostname.length > 0 && !url.username && !url.password;
  } catch {
    return false;
  }
}

/** Cambodian numbers: +855 or a leading 0, then 8 or 9 digits not starting with 0. */
export function isCambodianPhone(value: string): boolean {
  const digits = value.replace(/[\s.\-()]/g, '');
  const national = digits.startsWith('+855')
    ? digits.slice(4)
    : digits.startsWith('0')
      ? digits.slice(1)
      : null;
  if (national === null) {
    return false;
  }
  return /^[1-9][0-9]{7,8}$/.test(national.startsWith('0') ? national.slice(1) : national);
}

export function checkLocalized(
  prefix: string,
  value: Localized,
  max: number,
  errors: FieldErrors,
): void {
  for (const locale of ['km', 'en'] as const) {
    const text = value[locale] ?? '';
    if (blank(text)) {
      errors[`${prefix}.${locale}`] = 'REQUIRED';
    } else if (length(text) > max) {
      errors[`${prefix}.${locale}`] = 'TOO_LONG';
    }
  }
}

export function checkChannels(channels: Channel[]): FieldErrors {
  const errors: FieldErrors = {};
  if (channels.length === 0) {
    errors['value'] = 'REQUIRED';
  } else if (channels.length > 10) {
    errors['value'] = 'TOO_MANY';
  }
  channels.forEach((channel, i) => {
    const field = `value[${i}]`;
    const raw = channel.value.trim();
    if (channel.type === 'PHONE' && !isCambodianPhone(raw)) {
      errors[`${field}.value`] = 'PHONE_INVALID';
    } else if (
      channel.type === 'EMAIL' &&
      !(raw.length <= 254 && /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(raw))
    ) {
      errors[`${field}.value`] = 'EMAIL_INVALID';
    } else if (channel.type === 'URL' && !isHttpsUrl(raw)) {
      errors[`${field}.value`] = 'HTTPS_URL_REQUIRED';
    }
    checkLocalized(`${field}.label`, channel.label, 60, errors);
  });
  return errors;
}

export function checkPolicyLinks(links: PolicyLinks): FieldErrors {
  const errors: FieldErrors = {};
  const present = POLICY_KEYS.filter(
    (key) => links[key] && (!blank(links[key]?.km) || !blank(links[key]?.en)),
  );
  if (present.length === 0) {
    errors['value'] = 'REQUIRED';
  }
  for (const key of present) {
    for (const locale of ['km', 'en'] as const) {
      if (!isHttpsUrl(links[key]?.[locale] ?? '')) {
        errors[`value.${key}.${locale}`] = 'HTTPS_URL_REQUIRED';
      }
    }
  }
  return errors;
}

/** Only the policies with an address entered are sent. */
export function policyLinksValue(links: PolicyLinks): PolicyLinks {
  const out: PolicyLinks = {};
  for (const key of POLICY_KEYS) {
    const link = links[key];
    if (link && (!blank(link.km) || !blank(link.en))) {
      out[key] = { km: link.km.trim(), en: link.en.trim() };
    }
  }
  return out;
}

export function checkHours(value: string): FieldErrors {
  const n = Number(value);
  return Number.isInteger(n) && n >= 1 && n <= 8760 && /^\d+$/.test(value.trim())
    ? {}
    : { value: 'OUT_OF_RANGE' };
}
