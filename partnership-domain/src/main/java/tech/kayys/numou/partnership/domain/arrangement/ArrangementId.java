package tech.kayys.numou.partnership.domain.arrangement;

import tech.kayys.numou.foundation.domain.identifier.DomainId;
import java.util.Objects;
import java.util.UUID;

/** Stable identity of a collaboration arrangement. */
public record ArrangementId(UUID value) implements DomainId<UUID> {
    public ArrangementId { Objects.requireNonNull(value, "value cannot be null"); }
    public static ArrangementId generate() { return new ArrangementId(UUID.randomUUID()); }
    public static ArrangementId of(UUID value) { return new ArrangementId(value); }
    @Override public String toString() { return value.toString(); }
}
