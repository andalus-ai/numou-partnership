package tech.kayys.numou.partnership.application.port;

import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.partnership.domain.arrangement.CollaborationArrangement;
import java.time.Instant;

public interface PartnershipOutbox {
    /** Append an event in the same transaction as aggregate and idempotency writes. */
    void append(TenantId tenantId, CollaborationArrangement arrangement, String eventType, Instant occurredAt);
}
