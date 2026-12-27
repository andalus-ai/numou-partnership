package tech.kayys.numou.partnership.domain.qualification;

import tech.kayys.numou.foundation.domain.identifier.DomainId;
import java.util.Objects;
import java.util.UUID;

public record QualificationId(UUID value) implements DomainId<UUID> {
    public QualificationId { Objects.requireNonNull(value, "value cannot be null"); }
    public static QualificationId generate() { return new QualificationId(UUID.randomUUID()); }
    public static QualificationId of(UUID value) { return new QualificationId(value); }
    public static QualificationId fromString(String value) { return new QualificationId(UUID.fromString(value)); }
    @Override public String toString() { return value.toString(); }
}
