# Numou Partnership

Reusable, industry-neutral capabilities for managing inter-organizational and multi-party collaboration in the Numou platform.

Partnership models durable collaboration relationships, partner roles, qualification records, collaboration terms, and partnership lifecycle. It is not a second identity master, CRM, procurement system, marketplace, contract repository, or finance ledger.

## Ownership

- Partnership owns collaboration relationships, role/participation within a collaboration, partner capability declarations, qualification workflows, collaboration arrangements, and partnership-specific lifecycle.
- Ecosystem/Party owns canonical people, organizations, and party identity; Identity owns authentication principals.
- CRM owns leads, opportunities, sales pipelines, and customer relationship engagement.
- Marketplace owns seller storefronts, listings, demand, matching, offers, carts, and checkout orchestration.
- Procurement/Supply Chain owns supplier sourcing, purchase orders, procurement execution, inventory, and fulfillment.
- Document owns document identity, immutable versions, and evidence links. Partnership stores references and review outcomes, not document binaries.
- Contract capability, where available, owns canonical contract lifecycle and execution semantics. Partnership references agreements and may own collaboration-specific terms only when no canonical contract owner exists; boundary must be audited before implementation.
- Finance owns Money, billing, payment, settlement, revenue sharing postings, and ledgers. Partnership may hold formula/term references but never financial balances or postings.
- Workflow owns reusable workflow execution; History/Audit owns shared history where available.

## Architecture

Use explicit tenant-scoped aggregates, trusted actor/tenant context, typed IDs, state transitions, revisioned terms, idempotency, optimistic concurrency, and durable event delivery. Keep domain code framework-neutral and integrate through public versioned contracts.

Read [AGENTS.md](AGENTS.md), [ownership and boundaries](docs/architecture/OWNERSHIP-AND-BOUNDARIES.md), and the [roadmap](docs/architecture/ROADMAP.md) before implementation.


## Initial implementation

The first executable increment is the framework-neutral `partnership-domain` module. It provides a tenant-scoped, multi-party `Partnership` aggregate, contextual `PartnershipParticipant` and `PartnershipRole`, typed `PartnershipId`, and an explicit lifecycle. It reuses Ecosystem's canonical `PartyRef`; it does not create another party identity model. See [ADR-001](docs/architecture/ADR-001-MULTI-PARTY-PARTNERSHIP-AGGREGATE.md).

The initial domain supports draft, activation, suspension, resume, withdrawal and termination. Qualification, council governance, contract integration, persistence, API and production adapters remain planned rather than implied complete.
