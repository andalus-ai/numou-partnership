package tech.kayys.numou.partnership.domain.model;

import tech.kayys.numou.ecosystem.domain.party.PartyRef;

import java.time.Instant;
import java.util.Objects;

/** A canonical party's participation in one collaboration and its contextual role. */
public record PartnershipParticipant(
        PartyRef party,
        PartnershipRole role,
        Instant joinedAt,
        ParticipationStatus status,
        Instant withdrawnAt
) {
    public PartnershipParticipant {
        Objects.requireNonNull(party, "party cannot be null");
        Objects.requireNonNull(role, "role cannot be null");
        Objects.requireNonNull(joinedAt, "joinedAt cannot be null");
        Objects.requireNonNull(status, "status cannot be null");
        if (withdrawnAt != null && withdrawnAt.isBefore(joinedAt)) {
            throw new IllegalArgumentException("withdrawnAt cannot precede joinedAt");
        }
        if ((status == ParticipationStatus.WITHDRAWN) != (withdrawnAt != null)) {
            throw new IllegalArgumentException("withdrawnAt must be present exactly when participation is withdrawn");
        }
    }

    /** Backward-compatible constructor for a newly joined, active participant. */
    public PartnershipParticipant(PartyRef party, PartnershipRole role, Instant joinedAt) {
        this(party, role, joinedAt, ParticipationStatus.ACTIVE, null);
    }

    public PartnershipParticipant withdraw(Instant at) {
        Objects.requireNonNull(at, "at cannot be null");
        if (status != ParticipationStatus.ACTIVE) {
            throw new IllegalStateException("only active participation can be withdrawn");
        }
        if (at.isBefore(joinedAt)) throw new IllegalArgumentException("withdrawal cannot precede joining");
        return new PartnershipParticipant(party, role, joinedAt, ParticipationStatus.WITHDRAWN, at);
    }
}
