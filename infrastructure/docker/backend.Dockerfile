# syntax=docker/dockerfile:1
# Backend image (Spring Boot, Java 21). Build context: backend/
#   docker build -f infrastructure/docker/backend.Dockerfile -t commerce-backend:dev backend
# Runtime configuration comes from environment variables (see .env.example); nothing secret is baked in.
#
# AWS-01, CPU architecture: an image runs only on the architecture it was built for. An Apple Silicon Mac builds
# linux/arm64 by default (Graviton EC2, e.g. t4g). For an x86 EC2 instance (e.g. t3) build linux/amd64:
#   docker buildx build --platform linux/amd64 -f infrastructure/docker/backend.Dockerfile \
#       -t commerce-backend:<version>-amd64 --load backend
# The Maven stage always runs on the build machine's own architecture (bytecode is portable), so a cross-build
# emulates only the small runtime stage. See docs/09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md (AWS-06).

FROM --platform=$BUILDPLATFORM eclipse-temurin:21.0.13_9-jdk-alpine-3.24 AS build
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -ntp -q dependency:go-offline
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -ntp -q package -DskipTests \
 && java -Djarmode=tools -jar target/commerce-backend.jar extract --layers --launcher --destination target/extracted

FROM eclipse-temurin:21.0.13_9-jre-alpine-3.24
# Task 20A: the pinned base image lags behind Alpine security releases (OpenSSL, GnuTLS, zlib, BusyBox advisories
# found by an OSV scan); take the fixed package versions of the same Alpine branch at build time.
RUN apk upgrade --no-cache \
 && addgroup -S -g 10001 commerce && adduser -S -D -H -u 10001 -G commerce commerce
WORKDIR /app
# Layers ordered from least to most frequently changed, for cache reuse.
COPY --from=build /workspace/target/extracted/dependencies/ ./
COPY --from=build /workspace/target/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/target/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/target/extracted/application/ ./
USER 10001:10001
ENV SPRING_PROFILES_ACTIVE=production \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=3s --start-period=60s --retries=3 \
  CMD wget -q -O /dev/null http://127.0.0.1:8080/actuator/health/liveness || exit 1
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
