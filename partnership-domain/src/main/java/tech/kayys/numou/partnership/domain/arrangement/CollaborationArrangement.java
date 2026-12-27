package tech.kayys.numou.partnership.domain.arrangement;

import tech.kayys.numou.ecosystem.domain.party.PartyRef;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.partnership.domain.model.ParticipationStatus;
import tech.kayys.numou.partnership.domain.model.Partnership;
import tech.kayys.numou.partnership.domain.model.PartnershipStatus;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Partnership-owned, versioned collaboration terms. It is not a legal contract,
 * document repository, workflow engine, or financial ledger.
 */
public record CollaborationArrangement(
        TenantId tenantId, ArrangementId id, tech.kayys.numou.partnership.domain.identifier.PartnershipId partnershipId,
        ArrangementStatus status, int activeTermsVersion, List<ArrangementTermsRevision> termsRevisions,
        long revision, Instant createdAt, Instant updatedAt) {
    public CollaborationArrangement {
        Objects.requireNonNull(tenantId, "tenantId cannot be null");
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(partnershipId, "partnershipId cannot be null");
        Objects.requireNonNull(status, "status cannot be null");
        Objects.requireNonNull(termsRevisions, "termsRevisions cannot be null");
        termsRevisions = List.copyOf(termsRevisions);
        if (termsRevisions.isEmpty()) throw new IllegalArgumentException("at least one terms revision is required");
        if (revision < 1) throw new IllegalArgumentException("revision must be positive");
        Objects.requireNonNull(createdAt, "createdAt cannot be null");
        Objects.requireNonNull(updatedAt, "updatedAt cannot be null");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt cannot precede createdAt");
        for (int i = 0; i < termsRevisions.size(); i++) {
            if (termsRevisions.get(i).version() != i + 1)
                throw new IllegalArgumentException("terms versions must be contiguous and ordered");
        }
        if (activeTermsVersion < 0 || activeTermsVersion > termsRevisions.size())
            throw new IllegalArgumentException("active terms version is outside revision history");
        if ((status == ArrangementStatus.ACTIVE) != (activeTermsVersion > 0))
            throw new IllegalArgumentException("active status requires an active terms version");
    }

    public static CollaborationArrangement propose(TenantId tenantId, ArrangementId id, Partnership partnership,
            String title, String summary, Instant effectiveFrom, Instant effectiveUntil,
            List<ArrangementCommitment> commitments, DecisionRule rule, Instant at) {
        Objects.requireNonNull(partnership, "partnership cannot be null");
        if (partnership.status() != PartnershipStatus.ACTIVE)
            throw new IllegalStateException("arrangements require an active partnership");
        if (!tenantId.equals(partnership.tenantId())) throw new IllegalArgumentException("tenant does not match partnership");
        validateCommitments(partnership, commitments);
        var terms = new ArrangementTermsRevision(1, title, summary, effectiveFrom, effectiveUntil,
                commitments, rule, java.util.Set.of(), at);
        return new CollaborationArrangement(tenantId, id, partnership.id(), ArrangementStatus.DRAFT,
                0, List.of(terms), 1, at, at);
    }

    /** Approves the pending latest terms. Activation is automatic once its explicit rule is met. */
    public CollaborationArrangement approve(PartyRef approver, Partnership partnership, Instant at) {
        requirePartnership(partnership);
        requireTime(at);
        if (status == ArrangementStatus.WITHDRAWN) throw new IllegalStateException("withdrawn arrangement cannot be approved");
        if (partnership.status() != PartnershipStatus.ACTIVE)
            throw new IllegalStateException("partnership must be active for approval");
        if (partnership.participants().stream().noneMatch(p -> p.status() == ParticipationStatus.ACTIVE
                && p.party().partyId().equals(approver.partyId())))
            throw new IllegalArgumentException("approver must be an active partnership participant");
        int latestIndex = termsRevisions.size() - 1;
        var nextTerms = new java.util.ArrayList<>(termsRevisions);
        var latest = nextTerms.get(latestIndex).approve(approver);
        nextTerms.set(latestIndex, latest);
        int activeCount = (int) partnership.participants().stream()
                .filter(p -> p.status() == ParticipationStatus.ACTIVE)
                .map(p -> p.party().partyId()).distinct().count();
        int required = latest.decisionRule().requiredApprovals(activeCount);
        long activeApprovals = latest.approvedPartyIds().stream()
                .filter(partyId -> partnership.participants().stream().anyMatch(p ->
                        p.status() == ParticipationStatus.ACTIVE
                        && p.party().partyId().value().equals(partyId)))
                .distinct().count();
        int nextActiveVersion = activeApprovals >= required ? latest.version() : activeTermsVersion;
        ArrangementStatus nextStatus = nextActiveVersion > 0 ? ArrangementStatus.ACTIVE : ArrangementStatus.DRAFT;
        return new CollaborationArrangement(tenantId, id, partnershipId, nextStatus, nextActiveVersion,
                nextTerms, Math.addExact(revision, 1), createdAt, at);
    }

    /** Appends a proposed amendment; the currently active terms remain effective until approval completes. */
    public CollaborationArrangement proposeAmendment(Partnership partnership, String title, String summary,
            Instant effectiveFrom, Instant effectiveUntil, List<ArrangementCommitment> commitments,
            DecisionRule rule, Instant at) {
        requirePartnership(partnership);
        requireTime(at);
        if (status != ArrangementStatus.ACTIVE) throw new IllegalStateException("only active arrangements can be amended");
        if (activeTermsVersion != termsRevisions.size())
            throw new IllegalStateException("the pending terms revision must be approved before another amendment");
        if (partnership.status() != PartnershipStatus.ACTIVE)
            throw new IllegalStateException("partnership must be active to amend terms");
        validateCommitments(partnership, commitments);
        var nextTerms = new java.util.ArrayList<>(termsRevisions);
        nextTerms.add(new ArrangementTermsRevision(termsRevisions.size() + 1, title, summary,
                effectiveFrom, effectiveUntil, commitments, rule, java.util.Set.of(), at));
        return new CollaborationArrangement(tenantId, id, partnershipId, status, activeTermsVersion,
                nextTerms, Math.addExact(revision, 1), createdAt, at);
    }

    public CollaborationArrangement withdraw(Instant at) {
        requireTime(at);
        if (status == ArrangementStatus.WITHDRAWN) throw new IllegalStateException("arrangement is already withdrawn");
        return new CollaborationArrangement(tenantId, id, partnershipId, ArrangementStatus.WITHDRAWN,
                activeTermsVersion, termsRevisions, Math.addExact(revision, 1), createdAt, at);
    }

    public ArrangementTermsRevision activeTerms() {
        if (activeTermsVersion == 0) throw new IllegalStateException("arrangement has no approved active terms");
        return termsRevisions.get(activeTermsVersion - 1);
    }

    private void requirePartnership(Partnership partnership) {
        Objects.requireNonNull(partnership, "partnership cannot be null");
        if (!tenantId.equals(partnership.tenantId()) || !partnershipId.equals(partnership.id()))
            throw new IllegalArgumentException("partnership reference or tenant does not match arrangement");
    }
    private void requireTime(Instant at) {
        Objects.requireNonNull(at, "at cannot be null");
        if (at.isBefore(updatedAt)) throw new IllegalArgumentException("operation time cannot precede updatedAt");
    }
    private static void validateCommitments(Partnership partnership, List<ArrangementCommitment> commitments) {
        Objects.requireNonNull(commitments, "commitments cannot be null");
        for (var commitment : commitments) {
            boolean active = partnership.participants().stream().anyMatch(p ->
                    p.status() == ParticipationStatus.ACTIVE
                    && p.party().partyId().equals(commitment.party().partyId()));
            if (!active) throw new IllegalArgumentException("commitment party must be an active partnership participant");
        }
    }
}
