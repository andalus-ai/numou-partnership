package tech.kayys.numou.partnership.application.port;

import tech.kayys.numou.foundation.domain.tenant.TenantId;
import java.util.function.Supplier;

/**
 * Executes once per tenant/key. Same key with a different fingerprint must fail.
 * The adapter must atomically persist the result with the supplied operation's
 * repository and outbox writes; replay returns the original result.
 */
public interface IdempotencyExecutor {
    <T> T execute(TenantId tenantId, String key, String fingerprint, Supplier<T> operation);
}
