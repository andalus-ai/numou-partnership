package tech.kayys.numou.partnership.domain.model;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.ecosystem.domain.party.PartyId;
import tech.kayys.numou.ecosystem.domain.party.PartyRef;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.partnership.domain.identifier.PartnershipId;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PartnershipTest {
    private static final Instant T0 = Instant.parse("2026-12-01T00:00:00Z");
    private static final TenantId TENANT = TenantId.of(UUID.fromString("a0b1c2d3-e4f5-4678-9012-3456789abcde"));
    private static final PartnershipRole DEVELOPER = PartnershipRole.of("developer");
    private static PartyRef party(String id) { return PartyRef.of(PartyId.fromString(id)); }

    @Test void draftStartsAtRevisionOneAndDoesNotInventPartyIdentity() {
        var p = Partnership.draft(TENANT, PartnershipId.generate(), "Joint delivery", "Region A", T0);
        assertEquals(PartnershipStatus.DRAFT, p.status());
        assertEquals(1, p.revision());
        assertTrue(p.participants().isEmpty());
    }

    @Test void supportsMoreThanTwoPartiesAndActivatesOnlyWithDistinctParties() {
        var p = Partnership.draft(TENANT, PartnershipId.generate(), "Consortium", "Project X", T0)
                .addParticipant(party("00000000-0000-0000-0000-000000000001"), DEVELOPER, T0.plusSeconds(1))
                .addParticipant(party("00000000-0000-0000-0000-000000000002"), PartnershipRole.of("consultant"), T0.plusSeconds(2))
                .addParticipant(party("00000000-0000-0000-0000-000000000003"), PartnershipRole.of("investor"), T0.plusSeconds(3));
        var active = p.activate(T0.plusSeconds(4));
        assertEquals(3, active.participants().size());
        assertEquals(PartnershipStatus.ACTIVE, active.status());
        assertEquals(5, active.revision());
        assertEquals(PartnershipStatus.DRAFT, p.status());
    }

    @Test void rejectsDuplicatePartyRoleButAllowsSamePartyInDistinctRoles() {
        var first = party("00000000-0000-0000-0000-000000000001");
        var p = Partnership.draft(TENANT, PartnershipId.generate(), "Purpose", "Scope", T0)
                .addParticipant(first, DEVELOPER, T0.plusSeconds(1));
        assertThrows(IllegalStateException.class,
                () -> p.addParticipant(first, DEVELOPER, T0.plusSeconds(2)));
        assertEquals(2, p.addParticipant(first, PartnershipRole.of("advisor"), T0.plusSeconds(2)).participants().size());
    }

    @Test void requiresTwoDistinctPartiesToActivate() {
        var p = Partnership.draft(TENANT, PartnershipId.generate(), "Purpose", "Scope", T0)
                .addParticipant(party("00000000-0000-0000-0000-000000000001"), DEVELOPER, T0.plusSeconds(1));
        assertThrows(IllegalStateException.class, () -> p.activate(T0.plusSeconds(2)));
    }

    @Test void lifecycleIsExplicitAndRevisioned() {
        var p = Partnership.draft(TENANT, PartnershipId.generate(), "Purpose", "Scope", T0)
                .addParticipant(party("00000000-0000-0000-0000-000000000001"), DEVELOPER, T0.plusSeconds(1))
                .addParticipant(party("00000000-0000-0000-0000-000000000002"), PartnershipRole.of("consultant"), T0.plusSeconds(2));
        var active = p.activate(T0.plusSeconds(3));
        var suspended = active.suspend(T0.plusSeconds(4));
        var resumed = suspended.resume(T0.plusSeconds(5));
        var withdrawn = resumed.withdraw(T0.plusSeconds(6));
        assertEquals(PartnershipStatus.SUSPENDED, suspended.status());
        assertEquals(PartnershipStatus.ACTIVE, resumed.status());
        assertEquals(PartnershipStatus.WITHDRAWN, withdrawn.status());
        assertEquals(7, withdrawn.revision());
    }

    @Test void rejectsTimeRegressionAndMutationOutsideDraft() {
        var p = Partnership.draft(TENANT, PartnershipId.generate(), "Purpose", "Scope", T0);
        assertThrows(IllegalArgumentException.class,
                () -> p.addParticipant(party("00000000-0000-0000-0000-000000000001"), DEVELOPER, T0.minusSeconds(1)));
        var populated = p.addParticipant(party("00000000-0000-0000-0000-000000000001"), DEVELOPER, T0.plusSeconds(1))
                .addParticipant(party("00000000-0000-0000-0000-000000000002"), PartnershipRole.of("consultant"), T0.plusSeconds(2))
                .activate(T0.plusSeconds(3));
        assertThrows(IllegalStateException.class,
                () -> populated.addParticipant(party("00000000-0000-0000-0000-000000000003"), DEVELOPER, T0.plusSeconds(4)));
    }

    @Test void rejectsBlankPurposeScopeAndRole() {
        assertThrows(IllegalArgumentException.class, () -> Partnership.draft(TENANT, PartnershipId.generate(), " ", "Scope", T0));
        assertThrows(IllegalArgumentException.class, () -> Partnership.draft(TENANT, PartnershipId.generate(), "Purpose", " ", T0));
        assertThrows(IllegalArgumentException.class, () -> PartnershipRole.of(" "));
    }
}
