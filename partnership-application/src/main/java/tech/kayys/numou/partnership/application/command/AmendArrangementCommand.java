package tech.kayys.numou.partnership.application.command;

import tech.kayys.numou.partnership.domain.arrangement.*;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record AmendArrangementCommand(
        ArrangementId arrangementId, long expectedRevision, String title, String summary,
        Instant effectiveFrom, Instant effectiveUntil, List<ArrangementCommitment> commitments,
        DecisionRule decisionRule, IdempotencyRequest idempotency) {
    public AmendArrangementCommand {
        Objects.requireNonNull(arrangementId); Objects.requireNonNull(commitments);
        commitments = List.copyOf(commitments); Objects.requireNonNull(decisionRule);
        Objects.requireNonNull(idempotency);
        if (expectedRevision < 1) throw new IllegalArgumentException("expectedRevision must be positive");
    }
}
