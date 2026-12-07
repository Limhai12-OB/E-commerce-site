/**
 * Where to go after signing in. Only a path inside this site is accepted, never another origin (open redirect): it
 * must start with a single "/", contain no backslash, scheme, or control character, and stay short. The language
 * prefix is added by the localized router. Anything else falls back to the account page.
 */
export function safeNextPath(value: string | null | undefined, fallback = '/account'): string {
  if (!value || value.length > 200) {
    return fallback;
  }
  if (!value.startsWith('/') || value.startsWith('//') || /[\\\u0000-\u001f\u007f]/.test(value)) {
    return fallback;
  }
  let decoded: string;
  try {
    decoded = decodeURIComponent(value);
  } catch {
    return fallback;
  }
  if (
    decoded.startsWith('//') ||
    decoded.includes('\\') ||
    /^\/[a-z][a-z0-9+.-]*:/i.test(decoded)
  ) {
    return fallback;
  }
  // A language prefix in the value would be doubled by the localized router.
  const withoutLocale = value.replace(/^\/(km|en)(?=\/|$)/, '') || '/';
  // Pages that make no sense after signing in.
  if (/^\/(sign-in|register|account-recovery)(\/|$|\?)/.test(withoutLocale)) {
    return fallback;
  }
  return withoutLocale;
}
