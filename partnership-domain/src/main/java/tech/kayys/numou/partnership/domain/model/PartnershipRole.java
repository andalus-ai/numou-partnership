package tech.kayys.numou.partnership.domain.model;

import java.util.Locale;
import java.util.Objects;

/** Extensible role code scoped to one partnership; it is not a platform authorization role. */
public record PartnershipRole(String code) {
    public PartnershipRole {
        Objects.requireNonNull(code, "code cannot be null");
        code = code.trim().toUpperCase(Locale.ROOT);
        if (code.isBlank() || !code.matches("[A-Z][A-Z0-9_.-]{1,63}")) {
            throw new IllegalArgumentException("role code must contain 2-64 valid characters");
        }
    }
    public static PartnershipRole of(String code) { return new PartnershipRole(code); }
}
