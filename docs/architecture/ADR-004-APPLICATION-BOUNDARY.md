# ADR-004: Framework-Neutral Arrangement Application Boundary

- **Status:** Accepted for the initial application increment.
- **Date:** 2026-12-28

## Context

The domain model now supports versioned collaboration arrangements. Production use requires authenticated actor context, authorization, tenant-scoped repositories, optimistic concurrency, idempotent commands, and durable event publication without introducing transport or persistence technology into the domain.

## Decision

1. Add a separate `partnership-application` Maven module depending on `partnership-domain`; domain remains independent of application, adapters, Quarkus, SQL, and transport.
2. Application commands receive `TrustedActorContext`, which adapters must derive from authenticated security and tenant context. Caller-provided tenant or actor IDs must never be trusted as authorization evidence.
3. Every command is authorized against an explicit partnership action. Approval and amendment resolve the tenant-scoped arrangement and authorize before entering the idempotency replay path, so a replay is re-authorized.
4. Repositories require tenant IDs on every lookup. Arrangement writes include an expected domain revision and adapters must compare-and-write atomically; stale revisions raise an application concurrency exception.
5. Idempotency keys are tenant-scoped. The application computes a SHA-256 fingerprint from the trusted actor context and canonical command representation. Reuse of a key with a different fingerprint must fail; a valid replay returns the original result.
6. The unit-of-work boundary encloses idempotency execution, aggregate persistence, and outbox append. Adapter implementations must ensure these records commit atomically, typically in one database transaction. The application does not publish directly to a broker.
7. Outbox events are appended with the resulting aggregate revision and event type. Delivery, retry, deduplication, schema evolution, and dead-letter handling belong to an outbox adapter and consumer contracts.
8. No framework-specific HTTP resources, database implementation, or message broker adapter is introduced in this increment.

## Consequences

- Application use cases are testable with in-memory ports and remain transport-independent.
- Tenant isolation is explicit in repository contracts and must be enforced by adapter queries and database constraints.
- Idempotency and outbox correctness depend on transactional adapter implementations; interface presence alone is not production proof.
- Domain revision is used as the compare-and-write token; persistence adapters may additionally use a database version column.

## Deferred

- Database repository and migration implementation with tenant-aware unique constraints.
- Durable idempotency store and transactional outbox implementation.
- Authorization adapter and policy integration.
- HTTP/gRPC/event contracts, OpenAPI, error mapping, and consumer compatibility.
- Adapter integration tests for rollback, replay, cross-tenant isolation, and concurrent writers.
