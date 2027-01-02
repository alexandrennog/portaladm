package portaladm_backend_api.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import portaladm_backend_api.dateBase.Model.BackupKind;
import portaladm_backend_api.dateBase.Model.BackupStatus;
import portaladm_backend_api.dateBase.Model.LeadStatus;
import portaladm_backend_api.dateBase.Model.LicensePlan;
import portaladm_backend_api.dateBase.Model.LicenseStatus;

class SmallUtilsTest {

    @Test
    void licenseKeysHaveTheExpectedFormatAndDoNotRepeat() {
        LicenseKeyGenerator generator = new LicenseKeyGenerator();
        Set<String> seen = new HashSet<>();

        for (int i = 0; i < 2000; i++) {
            String key = generator.next();
            assertTrue(key.matches(LicenseKeyGenerator.FORMAT), key);
            assertEquals(23, key.length());
            assertTrue(seen.add(key), "chave repetida: " + key);
        }
    }

    @Test
    void listLimitDefaultsAndClamps() {
        assertEquals(500, ListLimit.of(null).getPageSize());
        assertEquals(1, ListLimit.of(0).getPageSize());
        assertEquals(1, ListLimit.of(-7).getPageSize());
        assertEquals(25, ListLimit.of(25).getPageSize());
        assertEquals(1000, ListLimit.of(1000).getPageSize());
        assertEquals(1000, ListLimit.of(5_000_000).getPageSize());
        assertEquals(0, ListLimit.of(10).getPageNumber());
    }

    @Test
    void textHelpers() {
        assertNull(Text.strip(null));
        assertEquals("a b", Text.strip("  a b \n"));
        assertNull(Text.email(null));
        assertEquals("ana@x.test", Text.email("  ANA@X.Test "));
        assertNull(Text.local(null, ZoneId.of("UTC")));
        assertEquals(LocalDateTime.of(2027, 1, 2, 11, 50),
                Text.local(Instant.parse("2027-01-02T14:50:00Z"), ZoneId.of("America/Fortaleza")));
    }

    @Test
    void enumsSpeakTheWordsThePanelUses() {
        assertEquals("Básico", LicensePlan.BASICO.label());
        assertEquals(LicensePlan.REDE, LicensePlan.fromLabel("rede"));
        assertEquals(LicensePlan.PROFISSIONAL, LicensePlan.fromLabel("  PROFISSIONAL "));
        assertEquals(LicensePlan.BASICO, LicensePlan.fromLabel("básico"));
        assertThrows(IllegalArgumentException.class, () -> LicensePlan.fromLabel("Ouro"));
        assertThrows(IllegalArgumentException.class, () -> LicensePlan.fromLabel(null));

        assertEquals("Automático", BackupKind.AUTOMATIC.label());
        assertEquals(BackupKind.MANUAL, BackupKind.fromLabel("manual"));
        assertThrows(IllegalArgumentException.class, () -> BackupKind.fromLabel("Semanal"));

        assertEquals("local-only", BackupStatus.LOCAL_ONLY.wire());
        assertEquals(BackupStatus.LOCAL_ONLY, BackupStatus.fromWire("local-only"));
        assertEquals(BackupStatus.LOCAL_ONLY, BackupStatus.fromWire("LOCAL_ONLY"));
        assertThrows(IllegalArgumentException.class, () -> BackupStatus.fromWire("quebrado"));

        assertEquals("contacted", LeadStatus.CONTACTED.wire());
        assertEquals(LeadStatus.WON, LeadStatus.fromWire("won"));
        assertThrows(IllegalArgumentException.class, () -> LeadStatus.fromWire(""));

        assertEquals("expiring", LicenseStatus.EXPIRING.wire());
    }
}
