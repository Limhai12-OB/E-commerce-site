# ADR-010: AWS Hosting Topology

| Field | Value |
|---|---|
| ADR | ADR-010 |
| Version | 1.0 |
| Status | Proposed — pending project owner review |
| Date | 2026-12-06 |
| Source baseline | Commit `5794d0e` |

## Context

Production hosting on AWS is proposed by the brief. Budget (UBD-35), operations ownership (UBD-48), and volumes (UBD-34) are undecided. Pricing was not verified in this task.

## Decision

Initial (cost-conscious) option: one region, Amazon ECS on AWS Fargate running the backend and both Next.js applications behind one Application Load Balancer; Amazon RDS for PostgreSQL 18 Single-AZ with automated backups and point-in-time recovery; S3 for media; CloudFront with AWS WAF; Route 53; ACM; Secrets Manager; CloudWatch. Resilient option for later: RDS Multi-AZ, at least two tasks per service across zones, a read replica for reporting, cross-region backup copies. Region: Asia Pacific (Thailand) if every required service and PostgreSQL 18 are available there; otherwise Asia Pacific (Singapore).

## Alternatives

- Single EC2 instance with Docker Compose: cheapest, but manual patching, scaling, and recovery for a small team.
- AWS Elastic Beanstalk or Lightsail containers: fewer controls for networking and deployment.
- Kubernetes (EKS): rejected; operational overhead.

## Rationale

Managed services minimize operational work; Fargate removes server patching; the topology grows to the resilient option without redesign.

## Consequences

- Fargate, NAT gateways, load balancer, and RDS have fixed monthly costs that must be priced with the AWS Pricing Calculator before approval.
- Region choice affects latency from Cambodia and service availability; data residency depends on UBD-29.

## Dependencies

Project owner review of cost; UBD-29, UBD-35, UBD-48.
