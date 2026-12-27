package tech.kayys.numou.partnership.domain.identifier;

import tech.kayys.numou.foundation.domain.identifier.DomainId;

import java.util.Objects;
import java.util.UUID;

/** Stable identity of a collaboration relationship. */
public record PartnershipId(UUID value) implements DomainId<UUID> {
    public PartnershipId {
        Objects.requireNonNull(value, "value cannot be null");
    }
    public static PartnershipId generate() { return new PartnershipId(UUID.randomUUID()); }
    public static PartnershipId of(UUID value) { return new PartnershipId(value); }
    public static PartnershipId fromString(String value) { return new PartnershipId(UUID.fromString(value)); }
    @Override public String toString() { return value.toString(); }
}
