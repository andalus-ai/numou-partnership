# ADR-002: Qualification and Capability Assessment

- Status: Accepted for the initial domain model
- Date: 2026-12-28
- Scope: numou-partnership

## Context

Partnerships need to record whether a participant declares or demonstrates a capability relevant to a collaboration. The model must support different industries and qualification schemes without owning a universal credential catalogue, party identity, document storage, or authentication.

## Decision

1. A PartnershipQualification is a party-scoped claim with an extensible code and human-readable title. It is not a fixed enum of professions, certificates, or industries.
2. The subject, issuer, and assessor reuse canonical Ecosystem PartyRef references. No Party or Organization aggregate is introduced here.
3. Evidence is represented by opaque QualificationEvidenceReference values. Document owns the referenced document, version, access control, retention, and bytes.
4. A declaration is not verification. A claim must have evidence before it can enter review; verification or rejection requires an assessor distinct from the subject.
5. Assessment outcome, assessor reference, assessment time, and optional note are retained as provenance. Revocation is an explicit subsequent state and does not erase the earlier verification record.
6. Validity is bounded by validFrom inclusive and validUntil exclusive. isValidAt combines the verification state with this interval. Expiry is a temporal determination, not an automatic mutation or proof of revocation.
7. Every domain transition increments a revision. Persistence adapters must enforce expected-revision concurrency and tenant scoping; domain types remain framework-neutral.

## Consequences

- Consumers must decide which qualification codes and issuers are acceptable for their own context; a VERIFIED state is an assessment record, not a universal trust guarantee.
- Authorization of assessors, tenant access, evidence visibility, and audit delivery belong in application/adapters and must be enforced before commands reach the aggregate.
- The model does not copy document metadata or binaries and does not claim that an attached file is authentic.
- Taxonomy governance, richer assessment criteria, renewal/supersession workflows, and persistence are future work.

## Initial lifecycle

DECLARED -> UNDER_REVIEW -> VERIFIED | REJECTED

VERIFIED -> REVOKED

A rejected or revoked claim is not silently reopened; a new claim or an explicit future supersession model is required.
