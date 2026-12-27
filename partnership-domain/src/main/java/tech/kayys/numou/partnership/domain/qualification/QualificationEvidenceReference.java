package tech.kayys.numou.partnership.domain.qualification;

import java.util.Objects;

/**
 * Opaque reference to evidence managed by the canonical Document capability.
 * This value never contains document bytes or asserts authenticity.
 */
public record QualificationEvidenceReference(String reference) {
    public QualificationEvidenceReference {
        Objects.requireNonNull(reference, "reference cannot be null");
        reference = reference.trim();
        if (reference.isEmpty()) throw new IllegalArgumentException("reference cannot be blank");
    }
}
