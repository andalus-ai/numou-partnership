package tech.kayys.numou.partnership.application.service;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.ecosystem.domain.party.PartyId;
import tech.kayys.numou.ecosystem.domain.party.PartyRef;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.partnership.application.command.ApproveArrangementCommand;
import tech.kayys.numou.partnership.application.command.IdempotencyRequest;
import tech.kayys.numou.partnership.application.context.TrustedActorContext;
import tech.kayys.numou.partnership.application.port.*;
import tech.kayys.numou.partnership.domain.arrangement.ArrangementId;
import tech.kayys.numou.partnership.domain.identifier.PartnershipId;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class CollaborationArrangementServiceSecurityTest {
    private final TenantId tenant = TenantId.generate();
    private final TrustedActorContext actor = new TrustedActorContext(
            tenant, PartyRef.of(PartyId.generate()), "subject-123");

    @Test
    void approvalLookupIsScopedToAuthenticatedTenantBeforeAuthorization() {
        AtomicBoolean transactionStarted = new AtomicBoolean();
        AtomicBoolean authorizationCalled = new AtomicBoolean();
        CollaborationArrangementRepository arrangements = new CollaborationArrangementRepository() {
            @Override public Optional<tech.kayys.numou.partnership.domain.arrangement.CollaborationArrangement>
            findById(TenantId requestedTenant, ArrangementId id) {
                assertEquals(tenant, requestedTenant);
                return Optional.empty();
            }
            @Override public void save(TenantId tenantId,
                    tech.kayys.numou.partnership.domain.arrangement.CollaborationArrangement arrangement,
                    long expectedRevision) { fail("save must not be called"); }
        };
        CollaborationArrangementService service = service(arrangements,
                (a, p, action) -> authorizationCalled.set(true), transactionStarted);

        assertThrows(ArrangementNotFoundException.class, () -> service.approve(actor,
                new ApproveArrangementCommand(ArrangementId.generate(), 1, new IdempotencyRequest("request-1"))));
        assertFalse(authorizationCalled.get(), "a missing tenant-scoped resource must not be authorized");
        assertFalse(transactionStarted.get(), "a missing resource must not enter a write transaction");
    }

    @Test
    void authorizationFailurePreventsTransactionAndIdempotencyExecution() {
        AtomicBoolean transactionStarted = new AtomicBoolean();
        AtomicBoolean idempotencyStarted = new AtomicBoolean();
        var arrangementId = ArrangementId.generate();
        var partnershipId = PartnershipId.generate();
        CollaborationArrangementRepository arrangements = new CollaborationArrangementRepository() {
            @Override public Optional<tech.kayys.numou.partnership.domain.arrangement.CollaborationArrangement>
            findById(TenantId requestedTenant, ArrangementId id) {
                assertEquals(tenant, requestedTenant);
                return Optional.of(new tech.kayys.numou.partnership.domain.arrangement.CollaborationArrangement(
                        tenant, arrangementId, partnershipId,
                        tech.kayys.numou.partnership.domain.arrangement.ArrangementStatus.DRAFT,
                        0, java.util.List.of(new tech.kayys.numou.partnership.domain.arrangement.ArrangementTermsRevision(
                                1, "Terms", "Summary", java.time.Instant.parse("2026-01-01T00:00:00Z"), null, java.util.List.of(),
                                tech.kayys.numou.partnership.domain.arrangement.DecisionRule.unanimous(),
                                java.util.Set.of(), java.time.Instant.parse("2026-01-01T00:00:00Z"))),
                        1, java.time.Instant.parse("2026-01-01T00:00:00Z"),
                        java.time.Instant.parse("2026-01-01T00:00:00Z")));
            }
            @Override public void save(TenantId tenantId,
                    tech.kayys.numou.partnership.domain.arrangement.CollaborationArrangement arrangement,
                    long expectedRevision) { fail("save must not be called"); }
        };
        PartnershipAuthorization deny = (a, p, action) -> {
            assertEquals(partnershipId, p);
            assertEquals(PartnershipAuthorization.PartnershipAction.APPROVE_ARRANGEMENT, action);
            throw new SecurityException("not authorized");
        };
        CollaborationArrangementService service = new CollaborationArrangementService(
                (t, id) -> Optional.empty(), arrangements, deny,
                new IdempotencyExecutor() {
                    @Override public <T> T execute(TenantId t, String k, String f, java.util.function.Supplier<T> operation) {
                        idempotencyStarted.set(true); return operation.get();
                    }
                },
                new PartnershipUnitOfWork() {
                    @Override public <T> T inTransaction(java.util.function.Supplier<T> work) {
                        transactionStarted.set(true); return work.get();
                    }
                },
                (t, a, e, at) -> fail("outbox must not be called"), Clock.systemUTC());

        assertThrows(SecurityException.class, () -> service.approve(actor,
                new ApproveArrangementCommand(arrangementId, 1, new IdempotencyRequest("request-2"))));
        assertFalse(transactionStarted.get());
        assertFalse(idempotencyStarted.get());
    }

    private CollaborationArrangementService service(CollaborationArrangementRepository arrangements,
            PartnershipAuthorization authorization, AtomicBoolean transactionStarted) {
        return new CollaborationArrangementService((t, id) -> Optional.empty(), arrangements, authorization,
                new IdempotencyExecutor() {
                    @Override public <T> T execute(TenantId t, String k, String f, java.util.function.Supplier<T> operation) {
                        return operation.get();
                    }
                },
                work -> { transactionStarted.set(true); return work.get(); },
                (t, a, e, at) -> fail("outbox must not be called"), Clock.systemUTC());
    }
}
