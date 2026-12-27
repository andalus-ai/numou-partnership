# ADR-003: Versioned Collaboration Arrangements

- **Status:** Accepted for the initial domain increment.
- **Date:** 2026-12-28

## Context

A partnership may need to record shared terms, each party's contributions and responsibilities, and how those terms are approved. These collaboration-specific concepts must not create a second general contract, document, workflow, or finance capability.

## Decision

1. Partnership owns a narrowly scoped `CollaborationArrangement` linked to one tenant-scoped `PartnershipId`.
2. Every proposal and amendment creates an immutable, ordered `ArrangementTermsRevision`. A revision contains a title, summary, effective interval, generic party commitments, and an explicit approval rule.
3. A commitment is descriptive and assigned to a canonical active partnership participant. Contribution and responsibility are neutral commitment types; domain-specific taxonomies remain configurable and external.
4. Approval is attached to the exact terms revision. Only currently active partnership participants may approve. Duplicate approval by the same canonical party is rejected.
5. The approval rule is explicit: unanimous, simple majority, or fixed quorum over distinct active partnership parties. Fixed quorum cannot exceed the active party count.
6. Initial terms become active when their rule is satisfied. For amendments, the previously active terms remain active until the new revision independently satisfies its approval rule. A second amendment cannot be proposed while a prior amendment is pending.
7. The arrangement records the active terms version separately from the latest proposed revision. Historical terms are never overwritten.
8. Tenant and partnership references are checked in the domain operation; application authorization and repository tenant isolation remain mandatory.
9. The model stores descriptive commitments only. It does not calculate, hold, or post money; Finance remains authoritative for monetary obligations, billing, settlement, and ledger entries.
10. The model does not represent legal execution or contract lifecycle. Where a canonical Contract capability is available, integrations must reference its stable contract and version identifiers. Document binaries and evidence remain in Document; workflow execution remains in Workflow.

## Consequences

- Arrangements can be used for bilateral and multi-party collaboration without industry-specific assumptions.
- Approval policy is explicit and testable rather than implied by a role.
- Consumers can distinguish active terms from a pending amendment.
- Domain revision is separate from persistence optimistic concurrency and event delivery.

## Deferred

- Canonical Contract capability compatibility and signed/executed contract references.
- Document evidence references for executed terms.
- Application authorization, idempotent commands, optimistic locking, audit/outbox, persistence, and API/event contracts.
- Effective-date activation scheduling, expiry, renewal, and dispute handling.
- Rich voting semantics such as abstention, recusals, weighted votes, delegated authority, and per-decision mandates. These require a separately governed policy contract.
