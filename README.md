# Numou Partnership

Reusable, industry-neutral capabilities for managing inter-organizational and multi-party collaboration in the Numou platform.

Partnership models durable collaboration relationships, partner roles, qualification records, collaboration arrangements with immutable terms revisions and explicit participant approval, and partnership lifecycle. It is not a second identity master, CRM, procurement system, marketplace, contract repository, or finance ledger.

## Ownership

- Partnership owns collaboration relationships, role/participation within a collaboration, partner capability declarations, qualification workflows, collaboration arrangements, and partnership-specific lifecycle.
- Ecosystem/Party owns canonical people, organizations, and party identity; Identity owns authentication principals.
- CRM owns leads, opportunities, sales pipelines, and customer relationship engagement.
- Marketplace owns seller storefronts, listings, demand, matching, offers, carts, and checkout orchestration.
- Procurement/Supply Chain owns supplier sourcing, purchase orders, procurement execution, inventory, and fulfillment.
- Document owns document identity, immutable versions, and evidence links. Partnership stores opaque references and review outcomes, not document binaries.
- Contract capability, where available, owns canonical contract lifecycle and execution semantics. Partnership references agreements and may own collaboration-specific terms only when no canonical contract owner exists; boundary must be audited before implementation.
- Finance owns Money, billing, payment, settlement, revenue sharing postings, and ledgers. Partnership may hold formula/term references but never financial balances or postings.
- Workflow owns reusable workflow execution; History/Audit owns shared history where available.

## Architecture

Use explicit tenant-scoped aggregates, trusted actor/tenant context, typed IDs, state transitions, revisioned terms, idempotency, optimistic concurrency, and durable event delivery. Keep domain code framework-neutral and integrate through public versioned contracts.

Read AGENTS.md, ownership and boundaries, and the roadmap before implementation.

## Initial implementation

The executable partnership-domain module currently provides a tenant-scoped, multi-party Partnership aggregate with contextual participation and lifecycle; typed PartnershipId and canonical Ecosystem PartyRef reuse; and PartnershipQualification for extensible party-scoped claims, opaque Document evidence references, validity windows, independent assessment, rejection and revocation provenance. Domain transitions are immutable and revisioned.

Qualification assessment is not a universal credential registry or authenticity guarantee. Verification records a domain assessment; consumers must apply their own policy and check the validity window. See ADR-001, ADR-002, and ADR-003.

The initial arrangement model records generic contributions/responsibilities and approval rules; it is not a legal contract or finance ledger. The framework-neutral application module now defines proposal, approval and amendment use cases; trusted actor context; authorization, tenant-scoped repository, optimistic concurrency, idempotency, unit-of-work and outbox ports. Concrete persistence, authorization and outbox adapters, transport APIs, council governance and production event delivery remain future increments. See ADR-004.
