import { fileURLToPath } from 'node:url';

import type { NextConfig } from 'next';
import createNextIntlPlugin from 'next-intl/plugin';

/**
 * Backend origin for the development proxy and for server-side requests. In production the load balancer routes
 * /api/v1/store/** and /api/v1/public/** to the backend before requests reach this server (ARCHITECTURE.md Section 7),
 * so the rewrite below only takes effect in local development and local production builds. Rewrites are fixed at
 * build time.
 */
const backend = (process.env.BACKEND_INTERNAL_URL ?? 'http://localhost:8080').replace(/\/+$/, '');

const securityHeaders = [
  { key: 'X-Content-Type-Options', value: 'nosniff' },
  { key: 'X-Frame-Options', value: 'DENY' },
  { key: 'Referrer-Policy', value: 'strict-origin-when-cross-origin' },
  { key: 'Permissions-Policy', value: 'camera=(), microphone=(), geolocation=(), payment=()' },
];

const config: NextConfig = {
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
  async rewrites() {
    return [
      { source: '/api/v1/store/:path*', destination: `${backend}/api/v1/store/:path*` },
      { source: '/api/v1/public/:path*', destination: `${backend}/api/v1/public/:path*` },
    ];
  },
  async headers() {
    return [{ source: '/:path*', headers: securityHeaders }];
  },
};

export default createNextIntlPlugin('./src/i18n/request.ts')(config);
