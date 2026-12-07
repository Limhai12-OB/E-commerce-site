# ADR-011: Product Search in PostgreSQL

| Field | Value |
|---|---|
| ADR | ADR-011 |
| Version | 1.0 |
| Status | Selected — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

FR-STO-002 requires product search in Khmer and English with targets TGT-02 (proposed). Khmer is written without spaces between words, so word-based full-text parsers do not segment it.

## Decision

Use PostgreSQL full-text search (`simple` configuration) on product translations for English and token-like terms, plus `pg_trgm` trigram indexes on names for partial and Khmer matching; rank results by match quality; limit page size. Review search quality with the real catalog before launch.

## Alternatives

- OpenSearch or Elasticsearch: rejected for Release 1; another cluster to run; Khmer analysis would still need custom configuration.
- External search service: rejected; cost and data sharing.

## Rationale

No extra infrastructure; adequate for a single-retailer catalog.

## Consequences

- Khmer search quality depends on trigram similarity; synonyms and stemming are limited.
- A dedicated search engine remains an option behind a `ProductSearch` interface.

## Dependencies

PostgreSQL extensions `pg_trgm` (available on Amazon RDS).
