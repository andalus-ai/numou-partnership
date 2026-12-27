# Numou Partnership Roadmap

Status: M0 ownership audit and M1 domain vocabulary have an initial implementation baseline; production capability remains incomplete.

## M0 — Ownership audit

**Checkpoint:** initial ownership baseline reviewed against the canonical Ecosystem Party reference and Project's project-specific commercial contract model. A general-purpose Contract repository was not found in the inspected public repository set; do not infer that a canonical contract capability exists. Re-audit before adding agreement lifecycle.
- Inspect Party/Ecosystem, CRM, Marketplace, Procurement, Contract, Document, Finance, Workflow, History, and Security.
- Decide what is genuinely Partnership-owned and identify published public contracts.
- Acceptance: reviewed ownership matrix and dependency plan.

## M1 — Domain vocabulary

**Checkpoint:** `partnership-domain` now contains `Partnership`, `PartnershipParticipant`, `PartnershipRole`, `PartnershipStatus` and `PartnershipId`. The aggregate is tenant-scoped, multi-party, revisioned and uses Ecosystem `PartyRef`. See [ADR-001](ADR-001-MULTI-PARTY-PARTNERSHIP-AGGREGATE.md).
- Define multi-party partnership, participation, roles, purpose, scope, term, status, and revision model.
- Define contextual capability declarations and qualification evidence.
- Acceptance: approved domain glossary and invariant catalogue.

## M2 — Lifecycle and qualification
- Implement onboarding, qualification, activation, suspension, withdrawal, expiry, renewal, and termination transitions as justified.
- Separate self-declaration from independent assessment.
- Acceptance: domain/application tests, tenant isolation, optimistic concurrency, idempotency.

## M3 — Collaboration arrangements
- Integrate canonical Contract capability if available; otherwise implement only a narrowly scoped collaboration arrangement model.
- Preserve immutable terms revisions and document evidence references.
- Acceptance: contract compatibility, authorization, and audit evidence.

## M4 — Council/review integration
- Define neutral council/review contracts with explicit mandates, authority, quorum, conflict-of-interest, and decision provenance.
- Support Sharia Council as optional profile without making religious policy mandatory.
- Acceptance: separate decision channels and no implicit cross-approval.

## M5 — Production adapters
- Add persistence, outbox/inbox, recovery, API/event compatibility, operational metrics, migration runbooks, and clean consumer build evidence.
- Acceptance: real database integration tests and adapter contract suites.
