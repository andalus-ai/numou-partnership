package tech.kayys.numou.partnership.application.service;

import org.junit.jupiter.api.Test;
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
}
