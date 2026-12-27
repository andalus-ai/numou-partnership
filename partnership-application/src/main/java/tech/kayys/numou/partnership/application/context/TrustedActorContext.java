package tech.kayys.numou.partnership.application.context;

import tech.kayys.numou.ecosystem.domain.party.PartyRef;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import java.util.Objects;

/** Derived by the transport/security adapter from authenticated, trusted request context. */
public record TrustedActorContext(TenantId tenantId, PartyRef actorParty, String actorSubject) {
    public TrustedActorContext {
        Objects.requireNonNull(tenantId, "tenantId cannot be null");
        Objects.requireNonNull(actorParty, "actorParty cannot be null");
        Objects.requireNonNull(actorSubject, "actorSubject cannot be null");
        actorSubject = actorSubject.trim();
        if (actorSubject.isEmpty()) throw new IllegalArgumentException("actorSubject cannot be blank");
    }
}
