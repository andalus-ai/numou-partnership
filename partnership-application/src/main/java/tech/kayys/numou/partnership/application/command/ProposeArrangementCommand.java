package tech.kayys.numou.partnership.application.command;

import tech.kayys.numou.partnership.domain.arrangement.*;
import tech.kayys.numou.partnership.domain.identifier.PartnershipId;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record ProposeArrangementCommand(
        ArrangementId arrangementId, PartnershipId partnershipId, String title, String summary,
        Instant effectiveFrom, Instant effectiveUntil, List<ArrangementCommitment> commitments,
        DecisionRule decisionRule, IdempotencyRequest idempotency) {
    public ProposeArrangementCommand {
        Objects.requireNonNull(arrangementId); Objects.requireNonNull(partnershipId);
        Objects.requireNonNull(commitments); commitments = List.copyOf(commitments);
        Objects.requireNonNull(decisionRule); Objects.requireNonNull(idempotency);
    }
}
