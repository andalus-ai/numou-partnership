# Numou Partnership — Agent and Contributor Guidance

## Before changing code
1. Read this file and all relevant architecture documents.
2. Inspect existing CRM, Marketplace, Procurement/Supply Chain, Party, Contract, Document, Finance, Workflow, and History capabilities before adding models.
3. Verify public artifacts and contracts; repository existence is not proof of publication or resolvability.
4. Record ownership changes and cross-capability decisions in ADRs.

## Domain boundaries
- Own durable collaboration relationships and arrangements between parties, not canonical party identity.
- Reference canonical Party/Organization IDs. Never create a parallel person, organization, address, contact, tenant, or authentication model.
- Distinguish a partner relationship from a CRM lead/opportunity, marketplace seller account, procurement supplier record, or contractual counterparty.
- CRM owns sales relationships and pipeline. Marketplace owns seller storefront/listing and buyer-seller transaction orchestration. Procurement owns sourcing and purchasing execution.
- Partnership may coordinate qualification relevant to a collaboration, but must not duplicate KYC, identity proofing, security authorization, or legally authoritative verification.
- Document owns document metadata, immutable versions, storage, and evidence links. Store references, provenance, and review decisions only.
- Reuse the canonical Contract capability if one exists. Do not create a parallel general-purpose contract engine. If no canonical owner exists, keep any collaboration terms narrowly scoped and record the boundary decision.
- Finance owns Money, billing, payment, revenue-share settlement, and ledger posting. Do not persist financial balances or create shadow wallets.
- Workflow owns generic workflow execution. Partnership owns domain states and required transitions, not a workflow engine.

## Governance and reliability
- Model collaboration purpose, parties, roles, responsibilities, scope, effective period, status, and revision history explicitly.
- Support multi-party arrangements without assuming a bilateral agreement.
- Qualifications must be typed, scoped, source-attributed, time-bounded, and reviewable; distinguish self-declared capabilities from independently verified qualifications.
- Model suspension, withdrawal, expiry, termination, renewal, and dispute states explicitly.
- Every decision records actor/authority, rationale, evidence references, timestamp, and policy/profile version.
- Tenant and actor are derived from trusted context; caller-supplied identifiers are never authorization.
- Enforce tenant scope in every query and database constraint. Use idempotency, optimistic concurrency, outbox/inbox, and durable recovery for side effects.
- Keep jurisdictional, regulatory, industry, and religious governance profiles optional and versioned.
- A Council is an authority/review body with explicit mandate and scope; it is not a synonym for a partner or a universal approval flag. Council membership, quorum, conflicts, opinions, resolutions, and independence must be explicit. Council review must not silently replace legal, regulatory, technical, or financial approvals.
- Sharia Council is one configurable council type/profile, not a mandatory dependency or default platform policy.

## Engineering
- Keep domain -> application -> SPI -> adapters dependency direction.
- No framework, SQL, transport, or vendor SDK dependencies in domain.
- Use forward-only migrations, tenant-aware constraints, immutable revisions, and adapter integration tests.
- Test multi-party invariants, authorization, tenant isolation, concurrency, idempotency, event replay, expiry, and recovery.
- Run actual tests and report commands/results. Never claim unexecuted checks passed.
- Do not merge PRs or make destructive changes without explicit authorization.
