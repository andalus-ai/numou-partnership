package tech.kayys.numou.partnership.domain.qualification;

import tech.kayys.numou.ecosystem.domain.party.PartyRef;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * A party's contextual capability or qualification claim within the partnership domain.
 * Taxonomy is extensible; issuer and assessor are canonical Party references.
 */
public record PartnershipQualification(
        QualificationId id,
        PartyRef subject,
        String code,
        String title,
        PartyRef issuer,
        Instant validFrom,
        Instant validUntil,
        List<QualificationEvidenceReference> evidence,
        QualificationStatus status,
        PartyRef assessedBy,
        Instant assessedAt,
        String assessmentNote,
        long revision,
        Instant createdAt,
        Instant updatedAt
) {
    public PartnershipQualification {
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(subject, "subject cannot be null");
        code = requireText(code, "code").toUpperCase(java.util.Locale.ROOT);
        title = requireText(title, "title");
        Objects.requireNonNull(validFrom, "validFrom cannot be null");
        if (validUntil != null && !validUntil.isAfter(validFrom)) {
            throw new IllegalArgumentException("validUntil must be after validFrom");
        }
        Objects.requireNonNull(evidence, "evidence cannot be null");
        evidence = List.copyOf(evidence);
        Objects.requireNonNull(status, "status cannot be null");
        Objects.requireNonNull(createdAt, "createdAt cannot be null");
        Objects.requireNonNull(updatedAt, "updatedAt cannot be null");
        if (revision < 1) throw new IllegalArgumentException("revision must be at least 1");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt cannot precede createdAt");
        if (assessedBy == null && (assessedAt != null || assessmentNote != null)) {
            throw new IllegalArgumentException("assessment metadata requires an assessor");
        }
        if (assessedBy != null && assessedAt == null) {
            throw new IllegalArgumentException("assessedAt is required when assessor is present");
        }
        if (assessedAt != null && assessedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("assessedAt cannot precede createdAt");
        }
        if ((status == QualificationStatus.VERIFIED || status == QualificationStatus.REJECTED)
                && assessedBy == null) {
            throw new IllegalArgumentException("assessed qualification requires assessor provenance");
        }
    }

    public static PartnershipQualification declare(
            QualificationId id, PartyRef subject, String code, String title,
            PartyRef issuer, Instant validFrom, Instant validUntil,
            List<QualificationEvidenceReference> evidence, Instant at) {
        Objects.requireNonNull(at, "at cannot be null");
        return new PartnershipQualification(id, subject, code, title, issuer, validFrom,
                validUntil, evidence, QualificationStatus.DECLARED, null, null, null, 1, at, at);
    }

    public PartnershipQualification attachEvidence(QualificationEvidenceReference reference, Instant at) {
        requireStatus(QualificationStatus.DECLARED);
        Objects.requireNonNull(reference, "reference cannot be null");
        requireTime(at);
        if (evidence.contains(reference)) throw new IllegalArgumentException("evidence reference already attached");
        var nextEvidence = new java.util.ArrayList<>(evidence);
        nextEvidence.add(reference);
        return new PartnershipQualification(id, subject, code, title, issuer, validFrom, validUntil,
                nextEvidence, status, assessedBy, assessedAt, assessmentNote,
                Math.addExact(revision, 1), createdAt, at);
    }

    public PartnershipQualification submitForReview(Instant at) {
        requireStatus(QualificationStatus.DECLARED);
        requireTime(at);
        if (evidence.isEmpty()) throw new IllegalStateException("evidence is required before review");
        return copy(QualificationStatus.UNDER_REVIEW, null, null, null, at);
    }

    public PartnershipQualification verify(PartyRef assessor, String note, Instant at) {
        return assess(QualificationStatus.VERIFIED, assessor, note, at);
    }

    public PartnershipQualification reject(PartyRef assessor, String note, Instant at) {
        return assess(QualificationStatus.REJECTED, assessor, note, at);
    }

    public PartnershipQualification revoke(PartyRef assessor, String reason, Instant at) {
        requireStatus(QualificationStatus.VERIFIED);
        Objects.requireNonNull(assessor, "assessor cannot be null");
        requireIndependentAssessor(assessor);
        requireTime(at);
        return copy(QualificationStatus.REVOKED, assessor, at, requireText(reason, "reason"), at);
    }

    public boolean isValidAt(Instant at) {
        Objects.requireNonNull(at, "at cannot be null");
        return status == QualificationStatus.VERIFIED
                && !at.isBefore(validFrom)
                && (validUntil == null || at.isBefore(validUntil));
    }

    private PartnershipQualification assess(QualificationStatus result, PartyRef assessor, String note, Instant at) {
        requireStatus(QualificationStatus.UNDER_REVIEW);
        Objects.requireNonNull(assessor, "assessor cannot be null");
        requireIndependentAssessor(assessor);
        requireTime(at);
        return copy(result, assessor, at, note == null ? null : requireText(note, "assessment note"), at);
    }

    private void requireIndependentAssessor(PartyRef assessor) {
        if (subject.partyId().equals(assessor.partyId())) {
            throw new IllegalArgumentException("subject cannot independently assess its own qualification");
        }
    }

    private PartnershipQualification copy(QualificationStatus next, PartyRef assessor,
            Instant assessedAt, String note, Instant at) {
        return new PartnershipQualification(id, subject, code, title, issuer, validFrom, validUntil,
                evidence, next, assessor, assessedAt, note, Math.addExact(revision, 1), createdAt, at);
    }

    private void requireStatus(QualificationStatus expected) {
        if (status != expected) throw new IllegalStateException("expected " + expected + " but was " + status);
    }
    private void requireTime(Instant at) {
        Objects.requireNonNull(at, "at cannot be null");
        if (at.isBefore(updatedAt)) throw new IllegalArgumentException("operation time cannot precede updatedAt");
    }
    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " cannot be null");
        String normalized = value.trim();
        if (normalized.isEmpty()) throw new IllegalArgumentException(field + " cannot be blank");
        return normalized;
    }
}
