package tech.kayys.numou.partnership.application.service;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.ecosystem.domain.party.PartyId;
import tech.kayys.numou.ecosystem.domain.party.PartyRef;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.partnership.application.command.*;
import tech.kayys.numou.partnership.application.context.TrustedActorContext;
import tech.kayys.numou.partnership.domain.arrangement.*;
import tech.kayys.numou.partnership.domain.identifier.PartnershipId;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RequestFingerprintTest {
    @Test void fingerprintsAreStableAndSensitiveToCommandChanges() {
        String first = RequestFingerprint.sha256("tenant|actor|approve:arrangement-1:revision-4");
        String replay = RequestFingerprint.sha256("tenant|actor|approve:arrangement-1:revision-4");
        String changed = RequestFingerprint.sha256("tenant|actor|approve:arrangement-1:revision-5");
        assertEquals(first, replay);
        assertNotEquals(first, changed);
        assertEquals(64, first.length());
        assertTrue(first.matches("[a-f0-9]{64}"));
    }

    @Test void proposalFingerprintUsesUnambiguousFieldsAndOperationVersion() {
        TrustedActorContext actor = new TrustedActorContext(
                TenantId.generate(), PartyRef.of(PartyId.generate()), "subject");
        var partnershipId = PartnershipId.generate();
        var arrangementId = ArrangementId.generate();
        var at = Instant.parse("2027-01-01T00:00:00Z");
        var first = new ProposeArrangementCommand(arrangementId, partnershipId, "A|B", "C",
                at, null, List.of(), DecisionRule.unanimous(), new IdempotencyRequest("key-1"));
        var replay = new ProposeArrangementCommand(arrangementId, partnershipId, "A|B", "C",
                at, null, List.of(), DecisionRule.unanimous(), new IdempotencyRequest("different-key"));
        var changed = new ProposeArrangementCommand(arrangementId, partnershipId, "A", "B|C",
                at, null, List.of(), DecisionRule.unanimous(), new IdempotencyRequest("key-1"));
        assertEquals(RequestFingerprint.forProposal(actor, first), RequestFingerprint.forProposal(actor, replay));
        assertNotEquals(RequestFingerprint.forProposal(actor, first), RequestFingerprint.forProposal(actor, changed));
        assertNotEquals(RequestFingerprint.forProposal(actor, first),
                RequestFingerprint.forApproval(actor, new ApproveArrangementCommand(
                        arrangementId, 1, new IdempotencyRequest("key-1"))));
    }
}
