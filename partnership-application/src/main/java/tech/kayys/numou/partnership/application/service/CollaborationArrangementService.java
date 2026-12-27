package tech.kayys.numou.partnership.application.service;

import tech.kayys.numou.partnership.application.command.*;
import tech.kayys.numou.partnership.application.context.TrustedActorContext;
import tech.kayys.numou.partnership.application.port.*;
import tech.kayys.numou.partnership.domain.arrangement.CollaborationArrangement;
import tech.kayys.numou.partnership.domain.arrangement.ArrangementStatus;
import tech.kayys.numou.partnership.domain.model.Partnership;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

/**
 * Framework-neutral application use cases. Security context is supplied by a trusted adapter;
 * every write, idempotency record and outbox append runs inside one unit of work.
 */
public final class CollaborationArrangementService {
    private final PartnershipRepository partnerships;
    private final CollaborationArrangementRepository arrangements;
    private final PartnershipAuthorization authorization;
    private final IdempotencyExecutor idempotency;
    private final PartnershipUnitOfWork unitOfWork;
    private final PartnershipOutbox outbox;
    private final Clock clock;

    public CollaborationArrangementService(PartnershipRepository partnerships,
            CollaborationArrangementRepository arrangements, PartnershipAuthorization authorization,
            IdempotencyExecutor idempotency, PartnershipUnitOfWork unitOfWork,
            PartnershipOutbox outbox, Clock clock) {
        this.partnerships = Objects.requireNonNull(partnerships);
        this.arrangements = Objects.requireNonNull(arrangements);
        this.authorization = Objects.requireNonNull(authorization);
        this.idempotency = Objects.requireNonNull(idempotency);
        this.unitOfWork = Objects.requireNonNull(unitOfWork);
        this.outbox = Objects.requireNonNull(outbox);
        this.clock = Objects.requireNonNull(clock);
    }

    public CollaborationArrangement propose(TrustedActorContext actor, ProposeArrangementCommand command) {
        Objects.requireNonNull(actor); Objects.requireNonNull(command);
        authorization.requireAllowed(actor, command.partnershipId(),
                PartnershipAuthorization.PartnershipAction.PROPOSE_ARRANGEMENT);
        String fingerprint = fingerprint(actor, command.toString());
        return unitOfWork.inTransaction(() -> idempotency.execute(actor.tenantId(),
                command.idempotency().key(), fingerprint, () -> {
                    Partnership partnership = partnerships.findById(actor.tenantId(), command.partnershipId())
                            .orElseThrow(PartnershipNotFoundException::new);
                    Instant now = clock.instant();
                    CollaborationArrangement arrangement = CollaborationArrangement.propose(
                            actor.tenantId(), command.arrangementId(), partnership, command.title(),
                            command.summary(), command.effectiveFrom(), command.effectiveUntil(),
                            command.commitments(), command.decisionRule(), now);
                    arrangements.save(actor.tenantId(), arrangement, 0);
                    outbox.append(actor.tenantId(), arrangement, "partnership.arrangement.proposed", now);
                    return arrangement;
                }));
    }

    public CollaborationArrangement approve(TrustedActorContext actor, ApproveArrangementCommand command) {
        Objects.requireNonNull(actor); Objects.requireNonNull(command);
        CollaborationArrangement authorizedTarget = arrangements.findById(actor.tenantId(), command.arrangementId())
                .orElseThrow(ArrangementNotFoundException::new);
        authorization.requireAllowed(actor, authorizedTarget.partnershipId(),
                PartnershipAuthorization.PartnershipAction.APPROVE_ARRANGEMENT);
        CollaborationArrangement authorizedTarget = arrangements.findById(actor.tenantId(), command.arrangementId())
                .orElseThrow(ArrangementNotFoundException::new);
        authorization.requireAllowed(actor, authorizedTarget.partnershipId(),
                PartnershipAuthorization.PartnershipAction.AMEND_ARRANGEMENT);
        String fingerprint = fingerprint(actor, command.toString());
        return unitOfWork.inTransaction(() -> idempotency.execute(actor.tenantId(),
                command.idempotency().key(), fingerprint, () -> {
                    CollaborationArrangement current = arrangements.findById(actor.tenantId(), command.arrangementId())
                            .orElseThrow(ArrangementNotFoundException::new);
                    if (current.revision() != command.expectedRevision())
                        throw new OptimisticConcurrencyException(command.expectedRevision(), current.revision());
                    Partnership partnership = partnerships.findById(actor.tenantId(), current.partnershipId())
                            .orElseThrow(PartnershipNotFoundException::new);
                    Instant now = clock.instant();
                    CollaborationArrangement updated = current.approve(actor.actorParty(), partnership, now);
                    arrangements.save(actor.tenantId(), updated, command.expectedRevision());
                    outbox.append(actor.tenantId(), updated, "partnership.arrangement.approved", now);
                    return updated;
                }));
    }

    public CollaborationArrangement amend(TrustedActorContext actor, AmendArrangementCommand command) {
        Objects.requireNonNull(actor); Objects.requireNonNull(command);
        String fingerprint = fingerprint(actor, command.toString());
        return unitOfWork.inTransaction(() -> idempotency.execute(actor.tenantId(),
                command.idempotency().key(), fingerprint, () -> {
                    CollaborationArrangement current = arrangements.findById(actor.tenantId(), command.arrangementId())
                            .orElseThrow(ArrangementNotFoundException::new);
                    if (current.revision() != command.expectedRevision())
                        throw new OptimisticConcurrencyException(command.expectedRevision(), current.revision());
                    Partnership partnership = partnerships.findById(actor.tenantId(), current.partnershipId())
                            .orElseThrow(PartnershipNotFoundException::new);
                    Instant now = clock.instant();
                    CollaborationArrangement updated = current.proposeAmendment(partnership,
                            command.title(), command.summary(), command.effectiveFrom(), command.effectiveUntil(),
                            command.commitments(), command.decisionRule(), now);
                    arrangements.save(actor.tenantId(), updated, command.expectedRevision());
                    outbox.append(actor.tenantId(), updated, "partnership.arrangement.amendment-proposed", now);
                    return updated;
                }));
    }

    private static String fingerprint(TrustedActorContext actor, String command) {
        return RequestFingerprint.sha256(actor.tenantId() + "|" + actor.actorParty().partyId()
                + "|" + actor.actorSubject() + "|" + command);
    }
}
