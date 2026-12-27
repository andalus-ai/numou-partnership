package tech.kayys.numou.partnership.domain.qualification;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.ecosystem.domain.party.PartyId;
import tech.kayys.numou.ecosystem.domain.party.PartyRef;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PartnershipQualificationTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static PartyRef party(String id) {
        return PartyRef.of(PartyId.fromString(id));
    }

    @Test
    void declarationRequiresEvidenceBeforeReviewAndIndependentAssessment() {
        var subject = party("10000000-0000-0000-0000-000000000001");
        var assessor = party("20000000-0000-0000-0000-000000000002");
        var claim = PartnershipQualification.declare(
                QualificationId.generate(), subject, "  safety.certified ", "Safety certification",
                null, NOW, NOW.plusSeconds(3600), List.of(), NOW);

        assertEquals("SAFETY.CERTIFIED", claim.code());
        assertEquals(QualificationStatus.DECLARED, claim.status());
        assertThrows(IllegalStateException.class, () -> claim.submitForReview(NOW.plusSeconds(1)));

        var evidenced = claim.attachEvidence(
                new QualificationEvidenceReference("document:version:123"), NOW.plusSeconds(1));
        assertThrows(IllegalArgumentException.class, () -> evidenced.attachEvidence(
                new QualificationEvidenceReference("document:version:123"), NOW.plusSeconds(2)));
        var underReview = evidenced.submitForReview(NOW.plusSeconds(2));
        assertThrows(IllegalArgumentException.class,
                () -> underReview.verify(subject, "self approval", NOW.plusSeconds(3)));

        var verified = underReview.verify(assessor, "Evidence checked", NOW.plusSeconds(3));
        assertEquals(QualificationStatus.VERIFIED, verified.status());
        assertEquals(4, verified.revision());
        assertTrue(verified.isValidAt(NOW.plusSeconds(3)));
        assertFalse(verified.isValidAt(NOW.plusSeconds(3600)));
    }

    @Test
    void rejectionAndRevocationPreserveAssessorProvenance() {
        var subject = party("10000000-0000-0000-0000-000000000001");
        var assessor = party("20000000-0000-0000-0000-000000000002");
        var claim = PartnershipQualification.declare(QualificationId.generate(), subject,
                "LICENSE", "Operating license", null, NOW, null,
                List.of(new QualificationEvidenceReference("doc:v1")), NOW)
                .submitForReview(NOW.plusSeconds(1));

        var rejected = claim.reject(assessor, "Issuer could not be confirmed", NOW.plusSeconds(2));
        assertEquals(assessor, rejected.assessedBy());
        assertEquals(QualificationStatus.REJECTED, rejected.status());
        assertThrows(IllegalStateException.class, () -> rejected.verify(assessor, null, NOW.plusSeconds(3)));

        var verified = claim.verify(assessor, null, NOW.plusSeconds(2));
        var revoked = verified.revoke(assessor, "Issuer withdrew the credential", NOW.plusSeconds(3));
        assertEquals(QualificationStatus.REVOKED, revoked.status());
        assertEquals("Issuer withdrew the credential", revoked.assessmentNote());
    }

    @Test
    void qualificationValidityIsBoundedByItsValidityWindow() {
        assertThrows(IllegalArgumentException.class, () ->
                PartnershipQualification.declare(QualificationId.generate(),
                        party("10000000-0000-0000-0000-000000000001"), "X", "X", null,
                        NOW, NOW, List.of(), NOW));
    }
}
