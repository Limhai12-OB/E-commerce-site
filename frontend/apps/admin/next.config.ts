import { fileURLToPath } from 'node:url';

import type { NextConfig } from 'next';
import createNextIntlPlugin from 'next-intl/plugin';

/**
 * Backend origin for the development proxy and for server-side requests. In production the load balancer routes
 * /api/v1/admin/** on the administrative host to the backend (ARCHITECTURE.md Section 7), so the rewrite below only
 * takes effect in local development and local production builds. Rewrites are fixed at build time.
 */
const backend = (process.env.BACKEND_INTERNAL_URL ?? 'http://localhost:8080').replace(/\/+$/, '');

const securityHeaders = [
  { key: 'X-Content-Type-Options', value: 'nosniff' },
  { key: 'X-Frame-Options', value: 'DENY' },
  { key: 'Referrer-Policy', value: 'same-origin' },
  { key: 'Permissions-Policy', value: 'camera=(), microphone=(), geolocation=(), payment=()' },
  // Staff pages are never indexed.
  { key: 'X-Robots-Tag', value: 'noindex, nofollow' },
];

const config: NextConfig = {
  // Keeps the PD-003 routes under /admin (ARCHITECTURE.md Section 7).
  basePath: '/admin',
  // Container builds set NEXT_OUTPUT=standalone (infrastructure/docker); `next start` serves the normal build.
  ...(process.env.NEXT_OUTPUT === 'standalone' ? { output: 'standalone' as const } : {}),
  outputFileTracingRoot: fileURLToPath(new URL('../..', import.meta.url)),
  transpilePackages: [
    '@commerce/api-client',
    '@commerce/config',
    '@commerce/tokens',
    '@commerce/ui',
    '@commerce/validation',
  ],
  poweredByHeader: false,
  reactStrictMode: true,
  async redirects() {
    return [{ source: '/', destination: '/admin', basePath: false, permanent: false }];
  },
  async rewrites() {
    return [
      {
        source: '/api/v1/admin/:path*',
        destination: `${backend}/api/v1/admin/:path*`,
        basePath: false,
      },
    ];
  },
  async headers() {
    return [{ source: '/:path*', headers: securityHeaders }];
  },
};

export default createNextIntlPlugin('./src/i18n/request.ts')(config);
