package tech.kayys.numou.partnership.domain.model;

import tech.kayys.numou.ecosystem.domain.party.PartyRef;

import java.time.Instant;
import java.util.Objects;

/** A canonical party's participation in one collaboration and its contextual role. */
public record PartnershipParticipant(
        PartyRef party,
        PartnershipRole role,
        Instant joinedAt
) {
    public PartnershipParticipant {
        Objects.requireNonNull(party, "party cannot be null");
        Objects.requireNonNull(role, "role cannot be null");
        Objects.requireNonNull(joinedAt, "joinedAt cannot be null");
    }
}
