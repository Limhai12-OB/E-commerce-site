# ADR-002: Backend Stack and Versions

| Field | Value |
|---|---|
| ADR | ADR-002 |
| Version | 1.0 |
| Status | Selected — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

The brief proposes Java 21, Spring Boot, Maven, Spring Security, Spring Data JPA, Bean Validation, PostgreSQL, Flyway, OpenAPI, Actuator, JUnit 5, and Testcontainers. Versions must be stable and mutually compatible. On 2026-12-06 the current Spring Boot lines are 4.2 (released 2026-11-19) and 4.1; the 3.5 line reached the end of open-source support in mid-2026.

## Decision

Use Java 21 LTS (Eclipse Temurin) and Spring Boot 4.2.x with the versions Spring Boot manages for Spring Framework 7.1, Spring Security, Spring Data JPA with Hibernate ORM, Spring Session JDBC, Flyway, JUnit, and Testcontainers 2.x; add Spring Modulith, springdoc-openapi 3.x, and ArchUnit at versions compatible with Spring Boot 4.2. Pin exact patch versions in Task 13. Fall back to Spring Boot 4.1.x if a required companion has no compatible release then. Use `RestClient`, not the deprecated `RestTemplate`.

## Alternatives

- Spring Boot 3.5: rejected; open-source support ended in 2026.
- Spring Boot 4.1: kept as the fallback; its open-source support ends earlier (published as July 2027).
- Java 25 LTS: a valid alternative with longer support; not selected because the brief fixes Java 21 and nothing in the design needs Java 25 features. Moving later is a low-risk upgrade.
- Gradle: rejected; Maven is proposed by the brief and is sufficient.

## Rationale

Current supported lines, managed dependency versions, and no preview features. Spring Boot's dependency management keeps the libraries mutually compatible.

## Consequences

- Spring Boot 4.x requires Jakarta EE 11 APIs and Hibernate 7; examples written for Spring Boot 3 need adaptation.
- A Spring Boot minor upgrade is planned roughly once a year to stay within open-source support.

## Dependencies

Official compatibility of Spring Modulith and springdoc-openapi with Spring Boot 4.2, checked at Task 13.
