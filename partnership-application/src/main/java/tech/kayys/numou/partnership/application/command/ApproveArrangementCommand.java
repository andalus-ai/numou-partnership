package tech.kayys.numou.partnership.application.command;

import tech.kayys.numou.partnership.domain.arrangement.ArrangementId;
import java.util.Objects;

public record ApproveArrangementCommand(ArrangementId arrangementId, long expectedRevision, IdempotencyRequest idempotency) {
    public ApproveArrangementCommand {
        Objects.requireNonNull(arrangementId); Objects.requireNonNull(idempotency);
        if (expectedRevision < 1) throw new IllegalArgumentException("expectedRevision must be positive");
    }
}
