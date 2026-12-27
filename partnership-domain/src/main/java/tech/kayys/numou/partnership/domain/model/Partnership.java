package tech.kayys.numou.partnership.domain.model;

import tech.kayys.numou.ecosystem.domain.party.PartyRef;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.partnership.domain.identifier.PartnershipId;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Tenant-scoped collaboration among two or more canonical parties.
 * The aggregate owns participation in this collaboration, never party identity.
 */
public record Partnership(
        TenantId tenantId,
        PartnershipId id,
        String purpose,
        String scope,
        PartnershipStatus status,
        long revision,
        List<PartnershipParticipant> participants,
        Instant createdAt,
        Instant updatedAt
) {
    public Partnership {
        Objects.requireNonNull(tenantId, "tenantId cannot be null");
        Objects.requireNonNull(id, "id cannot be null");
        purpose = requireText(purpose, "purpose");
        scope = requireText(scope, "scope");
        Objects.requireNonNull(status, "status cannot be null");
        Objects.requireNonNull(participants, "participants cannot be null");
        participants = List.copyOf(participants);
        Objects.requireNonNull(createdAt, "createdAt cannot be null");
        Objects.requireNonNull(updatedAt, "updatedAt cannot be null");
        if (revision < 1) throw new IllegalArgumentException("revision must be at least 1");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt cannot precede createdAt");
        ensureUniqueParticipation(participants);
        if (status == PartnershipStatus.ACTIVE && activeDistinctPartyCount(participants) < 2) {
            throw new IllegalArgumentException("an active partnership requires at least two active distinct parties");
        }
    }

    public static Partnership draft(TenantId tenantId, PartnershipId id, String purpose, String scope, Instant at) {
        Objects.requireNonNull(at, "at cannot be null");
        return new Partnership(tenantId, id, purpose, scope, PartnershipStatus.DRAFT, 1, List.of(), at, at);
    }

    public Partnership addParticipant(PartyRef party, PartnershipRole role, Instant at) {
        if (status != PartnershipStatus.DRAFT && status != PartnershipStatus.SUSPENDED) {
            throw new IllegalStateException("participants can be added only while draft or suspended");
        }
        requireTime(at);
        var participant = new PartnershipParticipant(party, role, at);
        if (participants.stream().anyMatch(p -> p.party().partyId().equals(party.partyId())
                && p.role().equals(role))) {
            throw new IllegalStateException("party already holds this role in the partnership");
        }
        var next = new java.util.ArrayList<>(participants);
        next.add(participant);
        return copy(status, next, at);
    }

    public Partnership activate(Instant at) {
        requireDraft();
        requireTime(at);
        long distinctParties = participants.stream().map(p -> p.party().partyId()).distinct().count();
        if (distinctParties < 2) {
            throw new IllegalStateException("an active partnership requires at least two distinct parties");
        }
        return copy(PartnershipStatus.ACTIVE, participants, at);
    }

    public Partnership suspend(Instant at) {
        requireStatus(PartnershipStatus.ACTIVE);
        requireTime(at);
        return copy(PartnershipStatus.SUSPENDED, participants, at);
    }

    public Partnership resume(Instant at) {
        requireStatus(PartnershipStatus.SUSPENDED);
        requireTime(at);
        if (activeDistinctPartyCount(participants) < 2) {
            throw new IllegalStateException("at least two active parties are required to resume");
        }
        return copy(PartnershipStatus.ACTIVE, participants, at);
    }

    /**
     * Withdraws one participant without withdrawing the collaboration itself.
     * If fewer than two distinct active parties remain, the partnership is suspended
     * until another party joins; its history remains intact.
     */
    public Partnership withdrawParticipant(PartyRef party, PartnershipRole role, Instant at) {
        if (status != PartnershipStatus.ACTIVE && status != PartnershipStatus.SUSPENDED) {
            throw new IllegalStateException("participant withdrawal requires an active or suspended partnership");
        }
        Objects.requireNonNull(party, "party cannot be null");
        Objects.requireNonNull(role, "role cannot be null");
        requireTime(at);
        var next = new java.util.ArrayList<>(participants);
        int index = -1;
        for (int i = 0; i < next.size(); i++) {
            var candidate = next.get(i);
            if (candidate.party().partyId().equals(party.partyId()) && candidate.role().equals(role)
                    && candidate.status() == ParticipationStatus.ACTIVE) {
                index = i;
                break;
            }
        }
        if (index < 0) throw new IllegalStateException("active participant role was not found");
        next.set(index, next.get(index).withdraw(at));
        PartnershipStatus nextStatus = status;
        if (status == PartnershipStatus.ACTIVE && activeDistinctPartyCount(next) < 2) {
            nextStatus = PartnershipStatus.SUSPENDED;
        }
        return copy(nextStatus, next, at);
    }

    public Partnership withdraw(Instant at) {
        requireStatus(PartnershipStatus.ACTIVE);
        requireTime(at);
        return copy(PartnershipStatus.WITHDRAWN, participants, at);
    }

    public Partnership terminate(Instant at) {
        if (status != PartnershipStatus.ACTIVE && status != PartnershipStatus.SUSPENDED) {
            throw new IllegalStateException("only active or suspended partnerships can be terminated");
        }
        requireTime(at);
        return copy(PartnershipStatus.TERMINATED, participants, at);
    }

    private Partnership copy(PartnershipStatus nextStatus, List<PartnershipParticipant> nextParticipants, Instant at) {
        return new Partnership(tenantId, id, purpose, scope, nextStatus,
                Math.addExact(revision, 1), nextParticipants, createdAt, at);
    }

    private static long activeDistinctPartyCount(List<PartnershipParticipant> participants) {
        return participants.stream().filter(p -> p.status() == ParticipationStatus.ACTIVE)
                .map(p -> p.party().partyId()).distinct().count();
    }

    private void requireDraft() {
        if (status != PartnershipStatus.DRAFT) throw new IllegalStateException("participants are editable only while draft");
    }
    private void requireStatus(PartnershipStatus expected) {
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
    private static void ensureUniqueParticipation(List<PartnershipParticipant> participants) {
        var keys = new java.util.HashSet<String>();
        for (var p : participants) {
            String key = p.party().partyId().value() + ":" + p.role().code();
            if (!keys.add(key)) throw new IllegalArgumentException("duplicate party and role participation");
        }
    }
}
