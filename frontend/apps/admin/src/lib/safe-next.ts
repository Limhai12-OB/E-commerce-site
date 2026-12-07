/**
 * Where to continue after signing in: a dashboard path only (never another origin), without backslashes, schemes,
 * or control characters. The `/admin` base path is added by the router.
 */
export function safeNextPath(value: string | null | undefined, fallback = '/'): string {
  if (!value || value.length > 300 || !value.startsWith('/') || value.startsWith('//')) {
    return fallback;
  }
  if (/[\\\u0000-\u001f\u007f]/.test(value)) {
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
  const path = value.replace(/^\/admin(?=\/|$)/, '') || '/';
  if (/^\/(sign-in|second-factor-enrollment|credential-setup)(\/|$|\?)/.test(path)) {
    return fallback;
  }
  return path;
}
