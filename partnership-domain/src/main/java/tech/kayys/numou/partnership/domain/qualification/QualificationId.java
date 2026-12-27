package tech.kayys.numou.partnership.domain.qualification;

import tech.kayys.numou.foundation.domain.id.DomainId;
import java.util.Objects;
import java.util.UUID;

public record QualificationId(UUID value) implements DomainId<UUID> {
    public QualificationId { Objects.requireNonNull(value, "value cannot be null"); }
    public static QualificationId generate() { return new QualificationId(UUID.randomUUID()); }
}
