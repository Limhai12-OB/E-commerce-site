# syntax=docker/dockerfile:1
# Customer Storefront image (Next.js standalone output). Build context: frontend/
#   docker build -f infrastructure/docker/storefront.Dockerfile -t commerce-storefront:dev frontend
# BACKEND_INTERNAL_URL is read at build time for the development proxy rewrite and at run time for server-side
# requests. In deployed environments the load balancer routes /api to the backend (ARCHITECTURE.md Section 7).

FROM node:26.14.0-alpine3.24 AS base
ENV NEXT_TELEMETRY_DISABLED=1
RUN npm install --global --no-fund --no-audit pnpm@12.16.1

FROM base AS build
WORKDIR /repo
COPY . .
RUN --mount=type=cache,id=pnpm-store,target=/root/.local/share/pnpm/store \
    pnpm install --frozen-lockfile --filter "@commerce/storefront..."
ARG BACKEND_INTERNAL_URL=http://backend:8080
ENV BACKEND_INTERNAL_URL=${BACKEND_INTERNAL_URL} \
    NEXT_OUTPUT=standalone
RUN pnpm --filter @commerce/storefront build

FROM node:26.14.0-alpine3.24
RUN addgroup -S -g 10001 commerce && adduser -S -D -H -u 10001 -G commerce commerce
WORKDIR /app
ENV NODE_ENV=production \
    NEXT_TELEMETRY_DISABLED=1 \
    HOSTNAME=0.0.0.0 \
    PORT=3000 \
    BACKEND_INTERNAL_URL=http://backend:8080
COPY --from=build --chown=10001:10001 /repo/apps/storefront/.next/standalone/ ./
COPY --from=build --chown=10001:10001 /repo/apps/storefront/.next/static/ ./apps/storefront/.next/static/
USER 10001:10001
EXPOSE 3000
HEALTHCHECK --interval=15s --timeout=3s --start-period=20s --retries=3 \
  CMD wget -q -O /dev/null http://127.0.0.1:3000/km || exit 1
CMD ["node", "apps/storefront/server.js"]
