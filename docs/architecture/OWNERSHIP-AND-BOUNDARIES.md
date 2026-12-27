# Partnership — Ownership and Domain Boundaries

Status: initial boundary baseline; implementation and sibling contracts require verification.

## 1. Purpose

Provide reusable domain capabilities for organizing durable collaboration among two or more parties. Collaboration may be commercial, professional, operational, strategic, consortium-based, or community-based.

## 2. Candidate domain concepts

- Partnership: durable collaboration relationship with purpose, scope, parties, roles, status, and effective period.
- PartnershipParty: a party's participation in a specific partnership, distinct from canonical Party identity.
- PartnershipRole: scoped responsibilities and authority within the collaboration.
- CapabilityDeclaration: partner-declared skills, services, capacity, assets, and coverage.
- Qualification: a typed, time-bounded assessment with evidence and provenance.
- CollaborationArrangement: versioned collaboration-specific terms and responsibilities.
- PartnershipReview: a scoped review decision and its evidence.
- Council: a review/authority body with a declared mandate, membership, quorum, conflict-of-interest controls, and decision record.

These are candidate concepts. Aggregate boundaries must follow invariants, concurrency, and lifecycle ownership.

## 3. Boundary matrix

| Concern | Owner | Partnership responsibility |
|---|---|---|
| Canonical person/organization/party | Ecosystem / Party | Reference |
| Authentication and authorization | Identity / Security | Consume trusted context and policy decisions |
| Leads, opportunities, sales activities | CRM | No duplication |
| Storefronts, listings, matching, offers, checkout | Marketplace | No duplication |
| Supplier sourcing, purchasing, inventory | Procurement / Supply Chain | No duplication |
| General contract lifecycle | Canonical Contract capability, subject to audit | Reference/coordinate |
| Documents and immutable evidence | Document | Reference |
| Money, payments, settlement, ledger | Finance | Reference/command |
| Generic workflow execution | Workflow | Domain state and transition requirements only |
| Shared audit/history | History / Audit | Emit events and references |
| Collaboration relationships and partner participation | Partnership | Own |

## 4. Qualification and trust

Do not collapse partner qualification into a boolean or imply that self-declaration is independent verification. Each qualification should identify:
- subject party and partnership scope;
- qualification type, criteria, and policy version;
- declared/verified/rejected/expired/suspended status;
- evidence references and evidence revisions;
- assessor and authority;
- effective and expiry/review timestamps;
- decision rationale and audit provenance.

A partner can be qualified for one service, geography, project type, or role and not another. Trust is contextual and time-bounded.

## 5. Council governance

Council is a neutral governance concept. A council has an explicit mandate, jurisdiction/scope, membership, quorum, independence and conflict-of-interest rules, decision types, and effective period. Its outputs may be advice, opinion, recommendation, certification, or approval only when the mandate explicitly grants that authority.

A Sharia Council is a specialization selected by an organization or engagement profile. Sharia-specific standards and review criteria are supplied by qualified governance configuration and are not hardcoded as universal Numou rules. Council review is independent from statutory/legal review, technical review, safety review, and financial approval unless a documented policy explicitly composes them.

The initial implementation should define an extensible review contract and avoid a standalone Council repository until ecosystem ownership is audited. Partnership may reference a council and its decisions; it must not assume it owns all council governance for every domain.

## 6. Reliability invariants

- Multi-party participation and role assignments are revisioned and tenant-scoped.
- Effective periods cannot silently overlap where the partnership policy prohibits overlap.
- Qualification decisions are scoped and evidence-backed.
- Every review records authority, actor, policy version, rationale, and immutable evidence references.
- Withdrawal, suspension, expiry, and termination are explicit transitions.
- Replayed commands are idempotent and re-authorized.
- Outbox events commit with the partnership state change; consumers deduplicate by event ID.
- Cross-capability actions use durable orchestration and reconciliation, not assumed distributed transactions.

## 7. Open decisions

1. Audit whether a canonical Contract module already owns collaboration agreements.
2. Audit whether Party/Organization has partner classifications or relationship primitives to reuse.
3. Define whether qualification assessment is owned here or by a shared trust/verification capability.
4. Define council governance ownership before creating a standalone governance module.
5. Align event envelope and tenant/actor context with Numou Foundation contracts.
