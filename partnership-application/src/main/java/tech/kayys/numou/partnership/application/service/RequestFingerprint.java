package tech.kayys.numou.partnership.application.service;

import tech.kayys.numou.partnership.application.command.*;
import tech.kayys.numou.partnership.application.context.TrustedActorContext;
import tech.kayys.numou.partnership.domain.arrangement.ArrangementCommitment;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Stable, unambiguous request fingerprints; never depends on record or collection toString(). */
final class RequestFingerprint {
    private RequestFingerprint() {}

    static String sha256(String canonicalRequest) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(canonicalRequest.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }

    static String forProposal(TrustedActorContext actor, ProposeArrangementCommand command) {
        Canonical c = actor("partnership-arrangement-propose-v1", actor);
        c.add("arrangementId", command.arrangementId());
        c.add("partnershipId", command.partnershipId());
        c.add("title", command.title());
        c.add("summary", command.summary());
        c.add("effectiveFrom", command.effectiveFrom());
        c.add("effectiveUntil", command.effectiveUntil());
        c.add("decisionMethod", command.decisionRule().method());
        c.add("fixedQuorum", command.decisionRule().fixedQuorum());
        c.add("commitmentCount", command.commitments().size());
        for (int i = 0; i < command.commitments().size(); i++) {
            ArrangementCommitment item = command.commitments().get(i);
            c.add("commitment." + i + ".partyId", item.party().partyId().value());
            c.add("commitment." + i + ".type", item.type());
            c.add("commitment." + i + ".description", item.description());
            c.add("commitment." + i + ".dueAt", item.dueAt());
        }
        return sha256(c.value());
    }

    static String forApproval(TrustedActorContext actor, ApproveArrangementCommand command) {
        Canonical c = actor("partnership-arrangement-approve-v1", actor);
        c.add("arrangementId", command.arrangementId());
        c.add("expectedRevision", command.expectedRevision());
        return sha256(c.value());
    }

    static String forAmendment(TrustedActorContext actor, AmendArrangementCommand command) {
        Canonical c = actor("partnership-arrangement-amend-v1", actor);
        c.add("arrangementId", command.arrangementId());
        c.add("expectedRevision", command.expectedRevision());
        c.add("title", command.title());
        c.add("summary", command.summary());
        c.add("effectiveFrom", command.effectiveFrom());
        c.add("effectiveUntil", command.effectiveUntil());
        c.add("decisionMethod", command.decisionRule().method());
        c.add("fixedQuorum", command.decisionRule().fixedQuorum());
        c.add("commitmentCount", command.commitments().size());
        for (int i = 0; i < command.commitments().size(); i++) {
            ArrangementCommitment item = command.commitments().get(i);
            c.add("commitment." + i + ".partyId", item.party().partyId().value());
            c.add("commitment." + i + ".type", item.type());
            c.add("commitment." + i + ".description", item.description());
            c.add("commitment." + i + ".dueAt", item.dueAt());
        }
        return sha256(c.value());
    }

    private static Canonical actor(String operation, TrustedActorContext actor) {
        Canonical c = new Canonical();
        c.add("operation", operation);
        c.add("tenantId", actor.tenantId());
        c.add("actorPartyId", actor.actorParty().partyId().value());
        c.add("actorSubject", actor.actorSubject());
        return c;
    }

    private static final class Canonical {
        private final StringBuilder value = new StringBuilder();
        void add(String name, Object raw) {
            String field = raw == null ? null : raw.toString();
            value.append(name.length()).append(':').append(name).append('=');
            if (field == null) value.append("-1:");
            else value.append(field.getBytes(StandardCharsets.UTF_8).length).append(':').append(field);
            value.append(';');
        }
        String value() { return value.toString(); }
    }
}
