package tech.kayys.numou.partnership.application.command;

import java.util.Objects;

/** Client-supplied idempotency key; request fingerprint is computed by the application service. */
public record IdempotencyRequest(String key) {
    public IdempotencyRequest {
        Objects.requireNonNull(key, "key cannot be null");
        key = key.trim();
        if (key.isEmpty() || key.length() > 200) throw new IllegalArgumentException("idempotency key must contain 1-200 characters");
    }
}
