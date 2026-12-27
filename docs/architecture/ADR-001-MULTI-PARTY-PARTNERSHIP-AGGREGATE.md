# ADR-001: Multi-Party Partnership Aggregate and Party Ownership

- **Status:** Accepted for the initial domain foundation.
- **Date:** 2026-12-28

## Context

Numou needs a reusable capability for durable collaboration among organizations and other parties. A collaboration can be bilateral or involve a consortium of several parties. Canonical identity, authentication, CRM engagement, procurement, contracts, finance and workflow are separate capabilities.

## Decision

1. **Partnership owns the collaboration relationship.** It owns purpose, scope, contextual participation, partnership roles, lifecycle and revision. It does not own canonical party identity.
2. **Canonical party references are reused.** The domain uses the existing Ecosystem `PartyRef` contract and does not create a second Party, Organization, address, contact or tenant model.
3. **Participation is contextual and historical.** A `PartnershipParticipant` identifies a canonical party, its role in this partnership, join time and participation status. Withdrawal is recorded on the participant record with its own timestamp; it does not mean the whole partnership has withdrawn. A party may hold multiple distinct roles; duplicate party/role episodes are rejected in this initial model.
4. **Multi-party is first-class.** Activation requires at least two distinct canonical parties, but there is no bilateral-only constraint or fixed maximum in the domain model.
5. **Role codes are extensible.** A `PartnershipRole` is a partnership-scoped semantic code, not a global authorization role or permission grant.
6. **Lifecycle is explicit and separate at each level.** Partnership states are DRAFT, ACTIVE, SUSPENDED, WITHDRAWN, EXPIRED and TERMINATED. Participation states are ACTIVE and WITHDRAWN. A participant can leave while the collaboration continues. If fewer than two distinct active parties remain, the partnership is automatically SUSPENDED; it can resume only after at least two active parties remain. Whole-partnership withdrawal remains a separate explicit transition. Expiry automation and renewal policies are deferred.
7. **Revisions are domain revisions.** Each meaningful aggregate mutation creates a new immutable aggregate snapshot and increments revision. Persistence optimistic-lock versions remain separate.
8. **Tenant and actor trust are application concerns.** TenantId is part of the aggregate, but caller-supplied tenant identifiers are not authorization. Application handlers must derive tenant and actor from trusted context and enforce tenant scope on every read/write.
9. **No generic contract or finance engine is introduced.** Contract lifecycle, payment, revenue share, settlement, balances and ledger postings remain owned by their canonical capabilities. Partnership may later reference contract and finance terms through versioned ports.
10. **Council is not a partnership participant role by default.** Council/review authority, mandate, quorum, conflicts and decisions require explicit governance contracts and remain a later milestone. A Sharia Council is an optional profile, never a universal platform dependency.
11. **No external side effects in the domain.** Persistence, workflow orchestration, evidence/document references, audit/outbox and cross-capability events belong in later application/SPI/adapter increments.

## Consequences

- The initial module depends on Foundation and the canonical Ecosystem domain reference contract.
- A partnership may have two or more parties and multiple contextual roles.
- The aggregate is framework-neutral and immutable at the public API boundary.
- Domain revision does not replace repository concurrency control.
- Cross-tenant isolation and authorization require application and adapter enforcement.

## Deferred

- Rejoining the same party/role as a new participation episode and richer effective-date intervals.
- Qualification declarations, evidence and independent assessments.
- Versioned collaboration arrangements and Contract capability audit.
- Council mandate, membership, quorum, conflict-of-interest and decision contracts.
- Repository/SPI, database constraints, optimistic locking and transactional outbox.
- Expiry/renewal policy and event contracts.
