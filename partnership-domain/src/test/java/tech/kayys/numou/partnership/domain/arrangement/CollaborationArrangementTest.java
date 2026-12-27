package tech.kayys.numou.partnership.domain.arrangement;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.ecosystem.domain.party.PartyId;
import tech.kayys.numou.ecosystem.domain.party.PartyRef;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.partnership.domain.identifier.PartnershipId;
import tech.kayys.numou.partnership.domain.model.Partnership;
import tech.kayys.numou.partnership.domain.model.PartnershipRole;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CollaborationArrangementTest {
    private static final Instant T0 = Instant.parse("2026-12-01T00:00:00Z");
    private static final TenantId TENANT = TenantId.of(UUID.fromString("a0b1c2d3-e4f5-4678-9012-3456789abcde"));
    private static PartyRef party(int n) {
        return PartyRef.of(PartyId.fromString("00000000-0000-0000-0000-" + String.format("%012d", n)));
    }
    private static Partnership partnership() {
        return Partnership.draft(TENANT, PartnershipId.generate(), "Shared delivery", "Region A", T0)
                .addParticipant(party(1), PartnershipRole.of("lead"), T0.plusSeconds(1))
                .addParticipant(party(2), PartnershipRole.of("member"), T0.plusSeconds(2))
                .addParticipant(party(3), PartnershipRole.of("advisor"), T0.plusSeconds(3))
                .activate(T0.plusSeconds(4));
    }
    private static List<ArrangementCommitment> commitments() {
        return List.of(
                new ArrangementCommitment(party(1), CommitmentType.CONTRIBUTION, "Provide specialist capability", null),
                new ArrangementCommitment(party(2), CommitmentType.RESPONSIBILITY, "Coordinate delivery", T0.plusSeconds(86400)));
    }
    private static CollaborationArrangement propose(Partnership p) {
        return CollaborationArrangement.propose(TENANT, ArrangementId.generate(), p, "Initial terms",
                "Shared delivery scope and operating principles", T0.plusSeconds(5), null,
                commitments(), DecisionRule.unanimous(), T0.plusSeconds(5));
    }

    @Test void unanimousApprovalActivatesExactTermsRevision() {
        var p = partnership();
        var draft = propose(p);
        assertEquals(ArrangementStatus.DRAFT, draft.status());
        var first = draft.approve(party(1), p, T0.plusSeconds(6));
        assertEquals(0, first.activeTermsVersion());
        var second = first.approve(party(2), p, T0.plusSeconds(7));
        assertEquals(0, second.activeTermsVersion());
        var active = second.approve(party(3), p, T0.plusSeconds(8));
        assertEquals(ArrangementStatus.ACTIVE, active.status());
        assertEquals(1, active.activeTermsVersion());
        assertEquals(3, active.activeTerms().approvedPartyIds().size());
        assertEquals(ArrangementStatus.DRAFT, draft.status());
    }

    @Test void amendmentDoesNotReplaceActiveTermsUntilItsOwnQuorumIsMet() {
        var p = partnership();
        var active = propose(p).approve(party(1), p, T0.plusSeconds(6))
                .approve(party(2), p, T0.plusSeconds(7))
                .approve(party(3), p, T0.plusSeconds(8));
        var amended = active.proposeAmendment(p, "Amended terms", "Updated responsibilities",
                T0.plusSeconds(20), null, commitments(), DecisionRule.simpleMajority(), T0.plusSeconds(9));
        assertEquals(1, amended.activeTermsVersion());
        assertEquals(2, amended.termsRevisions().size());
        var approved = amended.approve(party(1), p, T0.plusSeconds(10))
                .approve(party(2), p, T0.plusSeconds(11));
        assertEquals(2, approved.activeTermsVersion());
        assertEquals("Amended terms", approved.activeTerms().title());
        assertEquals("Initial terms", approved.termsRevisions().get(0).title());
    }

    @Test void approvalRequiresActiveParticipantAndRejectsDuplicateApproval() {
        var p = partnership();
        var draft = propose(p);
        assertThrows(IllegalArgumentException.class, () -> draft.approve(
                PartyRef.of(PartyId.fromString("00000000-0000-0000-0000-000000000099")), p, T0.plusSeconds(6)));
        var once = draft.approve(party(1), p, T0.plusSeconds(6));
        assertThrows(IllegalStateException.class, () -> once.approve(party(1), p, T0.plusSeconds(7)));
    }

    @Test void commitmentsMustBelongToActivePartnershipParticipants() {
        var p = partnership();
        var invalid = List.of(new ArrangementCommitment(party(99), CommitmentType.CONTRIBUTION, "Outside party", null));
        assertThrows(IllegalArgumentException.class, () -> CollaborationArrangement.propose(
                TENANT, ArrangementId.generate(), p, "Terms", "Summary", T0.plusSeconds(5), null,
                invalid, DecisionRule.unanimous(), T0.plusSeconds(5)));
    }

    @Test void tenantAndPartnershipReferencesAreEnforced() {
        var p = partnership();
        assertThrows(IllegalArgumentException.class, () -> CollaborationArrangement.propose(
                TenantId.of(UUID.fromString("b0b1c2d3-e4f5-4678-9012-3456789abcde")),
                ArrangementId.generate(), p, "Terms", "Summary", T0.plusSeconds(5), null,
                commitments(), DecisionRule.unanimous(), T0.plusSeconds(5)));
    }

    @Test void approvalFromWithdrawnParticipantDoesNotCountTowardCurrentQuorum() {
        var p = partnership();
        var draft = propose(p);
        var oneApproval = draft.approve(party(1), p, T0.plusSeconds(6));
        var changedPartnership = p.withdrawParticipant(party(1),
                PartnershipRole.of("lead"), T0.plusSeconds(7));
        var secondApproval = oneApproval.approve(party(2), changedPartnership, T0.plusSeconds(8));
        assertEquals(ArrangementStatus.DRAFT, secondApproval.status());
        assertEquals(0, secondApproval.activeTermsVersion());
        var completed = secondApproval.approve(party(3), changedPartnership, T0.plusSeconds(9));
        assertEquals(ArrangementStatus.ACTIVE, completed.status());
        assertEquals(1, completed.activeTermsVersion());
    }

    @Test void decisionRulesHaveExplicitAndValidatedThresholds() {
        assertEquals(3, DecisionRule.unanimous().requiredApprovals(3));
        assertEquals(2, DecisionRule.simpleMajority().requiredApprovals(3));
        assertEquals(2, DecisionRule.fixedQuorum(2).requiredApprovals(3));
        assertThrows(IllegalStateException.class, () -> DecisionRule.fixedQuorum(4).requiredApprovals(3));
        assertThrows(IllegalArgumentException.class, () -> DecisionRule.fixedQuorum(0));
    }
}
