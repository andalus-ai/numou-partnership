package tech.kayys.numou.partnership.application.command;

import java.util.Objects;

/** Client-provided key plus server-computed request fingerprint. */
public record IdempotencyRequest(String key, String fingerprint) {
    public IdempotencyRequest {
        Objects.requireNonNull(key, "key cannot be null");
        Objects.requireNonNull(fingerprint, "fingerprint cannot be null");
        key = key.trim();
        fingerprint = fingerprint.trim();
        if (key.isEmpty() || key.length() > 200) throw new IllegalArgumentException("idempotency key must contain 1-200 characters");
        if (!fingerprint.matches("[a-f0-9]{64}")) throw new IllegalArgumentException("fingerprint must be a SHA-256 hex digest");
    }
}
