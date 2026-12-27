package tech.kayys.numou.partnership.domain.arrangement;

import tech.kayys.numou.ecosystem.domain.party.PartyRef;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Immutable terms snapshot. Approvals attach to this exact version only. */
public record ArrangementTermsRevision(
        int version, String title, String termsSummary, Instant effectiveFrom, Instant effectiveUntil,
        List<ArrangementCommitment> commitments, DecisionRule decisionRule,
        Set<UUID> approvedPartyIds, Instant proposedAt) {
    public ArrangementTermsRevision {
        if (version < 1) throw new IllegalArgumentException("version must be positive");
        title = requireText(title, "title");
        termsSummary = requireText(termsSummary, "termsSummary");
        Objects.requireNonNull(effectiveFrom, "effectiveFrom cannot be null");
        if (effectiveUntil != null && !effectiveUntil.isAfter(effectiveFrom))
            throw new IllegalArgumentException("effectiveUntil must be after effectiveFrom");
        Objects.requireNonNull(commitments, "commitments cannot be null");
        commitments = List.copyOf(commitments);
        Objects.requireNonNull(decisionRule, "decisionRule cannot be null");
        Objects.requireNonNull(approvedPartyIds, "approvedPartyIds cannot be null");
        approvedPartyIds = Set.copyOf(new HashSet<>(approvedPartyIds));
        Objects.requireNonNull(proposedAt, "proposedAt cannot be null");
    }
    public ArrangementTermsRevision approve(PartyRef party) {
        Objects.requireNonNull(party, "party cannot be null");
        var next = new HashSet<>(approvedPartyIds);
        if (!next.add(party.partyId().value())) throw new IllegalStateException("party already approved this terms revision");
        return new ArrangementTermsRevision(version, title, termsSummary, effectiveFrom, effectiveUntil,
                commitments, decisionRule, next, proposedAt);
    }
    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " cannot be null");
        String normalized = value.trim();
        if (normalized.isEmpty()) throw new IllegalArgumentException(field + " cannot be blank");
        return normalized;
    }
}
