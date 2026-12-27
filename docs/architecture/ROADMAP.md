# Numou Partnership Roadmap

Status: M0 ownership audit, M1 collaboration vocabulary, M2 qualification, and the initial M3 collaboration-arrangement domain increment have executable baselines. Production capability remains incomplete.

## M0 — Ownership audit

Initial ownership baseline reviewed against canonical Ecosystem Party references and the Project-specific commercial contract model. A general-purpose Contract repository was not found in the inspected public repository set; do not infer that a canonical contract capability exists. Re-audit before adding agreement lifecycle.
- Inspect Party/Ecosystem, CRM, Marketplace, Procurement, Contract, Document, Finance, Workflow, History, and Security.
- Decide what is genuinely Partnership-owned and identify published public contracts.
- Acceptance: reviewed ownership matrix and dependency plan.

## M1 — Collaboration domain

The partnership-domain module contains a tenant-scoped, multi-party Partnership aggregate, contextual participants and roles, typed IDs, revisions, and lifecycle transitions. It reuses Ecosystem PartyRef. See ADR-001.
- Participant withdrawal is now recorded independently with joined/withdrawn timestamps and immutable status; it does not withdraw the whole collaboration. The partnership automatically suspends if fewer than two distinct active parties remain and can resume after a new participant joins.
- Same party/role rejoining as a separate participation episode remains future work.
- Acceptance: lifecycle invariants and domain tests.

## M2 — Qualification and capability assessment

PartnershipQualification supports extensible qualification codes, canonical Party subject/issuer/assessor references, opaque Document evidence references, validity windows, self-declaration, evidence-gated review, independent verification/rejection, revocation, provenance, and immutable revisions. See ADR-002.
- Add qualification taxonomy governance and policy-specific assessment criteria without hard-coded industry catalogues.
- Add application authorization, tenant-scoped persistence, idempotent commands, optimistic concurrency, and audit/outbox integration.
- Define expiry processing as a derived temporal condition; do not require a scheduled job for isValidAt correctness.
- Acceptance: domain tests, application authorization tests, tenant isolation, optimistic concurrency, idempotency.

## M3 — Collaboration arrangements
- Implemented baseline: tenant-scoped CollaborationArrangement linked to PartnershipId; immutable, ordered terms revisions; descriptive contributions and responsibilities; explicit unanimous, majority, or fixed-quorum approval; active participant-only approval; and active-terms preservation while amendments are pending. See ADR-003.
- Prevent overlapping pending amendments and preserve prior terms history. This is a collaboration terms record, not a legally executed contract.
- Re-audit for a canonical Contract capability before adding signed/executed contract integration. Keep Document evidence as opaque references and Finance as the owner of monetary obligations and postings.
- Remaining: application authorization, tenant-aware persistence, optimistic concurrency, idempotency, audit/outbox, APIs/events, and contract/document adapter compatibility.
- Acceptance: domain tests are necessary but not sufficient; add application authorization, tenant isolation, contract compatibility, and audit evidence.

## M4 — Council/review integration
- Define neutral council/review contracts with explicit mandates, authority, quorum, conflict-of-interest, and decision provenance.
- Support Sharia Council as optional profile without making religious policy mandatory.
- Acceptance: separate decision channels and no implicit cross-approval.

## M5 — Production adapters
- Add persistence, outbox/inbox, recovery, API/event compatibility, operational metrics, migration runbooks, and clean consumer build evidence.
- Acceptance: real database integration tests and adapter contract suites.
