package tech.kayys.numou.partnership.application.port;

import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.partnership.domain.arrangement.*;
import java.util.Optional;

/** Tenant-scoped repository; save must compare the expected domain revision atomically. */
public interface CollaborationArrangementRepository {
    Optional<CollaborationArrangement> findById(TenantId tenantId, ArrangementId arrangementId);
    void save(TenantId tenantId, CollaborationArrangement arrangement, long expectedRevision);
}
