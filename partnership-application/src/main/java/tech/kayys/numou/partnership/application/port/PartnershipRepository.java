package tech.kayys.numou.partnership.application.port;

import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.partnership.domain.identifier.PartnershipId;
import tech.kayys.numou.partnership.domain.model.Partnership;
import java.util.Optional;

public interface PartnershipRepository {
    Optional<Partnership> findById(TenantId tenantId, PartnershipId partnershipId);
}
