package tech.kayys.numou.partnership.domain.arrangement;

import tech.kayys.numou.ecosystem.domain.party.PartyRef;
import java.time.Instant;
import java.util.Objects;

/** A party's descriptive contribution or responsibility in one terms revision. */
public record ArrangementCommitment(PartyRef party, CommitmentType type, String description, Instant dueAt) {
    public ArrangementCommitment {
        Objects.requireNonNull(party, "party cannot be null");
        Objects.requireNonNull(type, "type cannot be null");
        Objects.requireNonNull(description, "description cannot be null");
        description = description.trim();
        if (description.isEmpty()) throw new IllegalArgumentException("description cannot be blank");
    }
}
