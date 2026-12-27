package tech.kayys.numou.partnership.application.port;

import tech.kayys.numou.partnership.application.context.TrustedActorContext;
import tech.kayys.numou.partnership.domain.identifier.PartnershipId;

public interface PartnershipAuthorization {
    void requireAllowed(TrustedActorContext actor, PartnershipId partnershipId, PartnershipAction action);
    enum PartnershipAction { PROPOSE_ARRANGEMENT, APPROVE_ARRANGEMENT, AMEND_ARRANGEMENT }
}
