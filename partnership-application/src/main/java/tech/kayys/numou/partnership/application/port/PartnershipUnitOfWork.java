package tech.kayys.numou.partnership.application.port;

import java.util.function.Supplier;

/** Transaction boundary shared by aggregate persistence, idempotency and outbox adapters. */
public interface PartnershipUnitOfWork {
    <T> T inTransaction(Supplier<T> work);
}
