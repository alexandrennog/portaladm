package portaladm_backend_api.DTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import portaladm_backend_api.dateBase.Model.BackupKind;
import portaladm_backend_api.dateBase.Model.BackupStatus;
import portaladm_backend_api.dateBase.Model.LicensePlan;
import portaladm_backend_api.support.Validation;

/** Regras de campo dos pedidos do painel (clientes, licenças, terminais, backups e leads), sem subir a aplicação. */
class PanelRequestsTest {

    private static final UUID ID = UUID.randomUUID();

    @Test
    void customerNormalizesAndValidates() {
        CustomerRequest ok = new CustomerRequest("  Aurora ", " Fortaleza ", " Marina ", "  MARINA@Aurora.Test ", null);

        assertEquals("Aurora", ok.name());
        assertEquals("Fortaleza", ok.city());
        assertEquals("Marina", ok.contact());
        assertEquals("marina@aurora.test", ok.email());
        assertTrue(Validation.errors(ok).isEmpty());

        Map<String, String> errors = Validation.errors(new CustomerRequest("   ", null, "", "abc", LocalDate.now()));
        assertEquals(4, errors.size(), errors.toString());
        assertEquals("Informe o nome da empresa.", errors.get("name"));
        assertEquals("Informe a cidade.", errors.get("city"));
        assertEquals("Informe o contato.", errors.get("contact"));
        assertEquals("Informe um email válido.", errors.get("email"));
    }

    @Test
    void customerLengthLimits() {
        Map<String, String> errors = Validation.errors(new CustomerRequest("n".repeat(121), "c".repeat(101), "p".repeat(121), "a".repeat(195) + "@x.test", null));

        assertEquals(4, errors.size(), errors.toString());
    }

    @Test
    void licenseLimits() {
        assertTrue(Validation.errors(new CreateLicenseRequest(ID, LicensePlan.REDE, 1, LocalDate.now())).isEmpty());
        assertTrue(Validation.errors(new CreateLicenseRequest(ID, LicensePlan.REDE, 1000, LocalDate.now())).isEmpty());
        assertEquals(1, Validation.errors(new CreateLicenseRequest(ID, LicensePlan.REDE, 0, LocalDate.now())).size());
        assertEquals(1, Validation.errors(new CreateLicenseRequest(ID, LicensePlan.REDE, 1001, LocalDate.now())).size());
        assertEquals(4, Validation.errors(new CreateLicenseRequest(null, null, null, null)).size());
        assertEquals(3, Validation.errors(new UpdateLicenseRequest(null, null, null)).size());
        assertEquals(1, Validation.errors(new BlockLicenseRequest(null)).size());
        assertTrue(Validation.errors(new BlockLicenseRequest(false)).isEmpty());
        assertTrue(Validation.errors(new RenewLicenseRequest(1)).isEmpty());
        assertTrue(Validation.errors(new RenewLicenseRequest(60)).isEmpty());
        assertEquals(1, Validation.errors(new RenewLicenseRequest(0)).size());
        assertEquals(1, Validation.errors(new RenewLicenseRequest(61)).size());
        assertEquals(1, Validation.errors(new RenewLicenseRequest(null)).size());
    }

    @Test
    void terminalVersionFormat() {
        for (String version : new String[] { "1.8.2", "2", "1.8.2-beta", "10.0.0+build5", "v1_2" }) {
            assertTrue(Validation.errors(new CreateTerminalRequest(ID, "Loja", "CAIXA 01", version)).isEmpty(), version);
        }
        for (String version : new String[] { "", "1 8 2", "versão", "1.0;drop", "1".repeat(31) }) {
            assertEquals(1, Validation.errors(new UpdateTerminalRequest("Loja", "CAIXA 01", version)).size(), version);
        }
    }

    @Test
    void terminalNormalizesText() {
        CreateTerminalRequest request = new CreateTerminalRequest(ID, "  Loja Centro ", " CAIXA 01 ", " 1.8.2 ");

        assertEquals("Loja Centro", request.store());
        assertEquals("CAIXA 01", request.name());
        assertEquals("1.8.2", request.version());
    }

    @Test
    void backupSize() {
        assertTrue(Validation.errors(new CreateBackupRequest(ID, null, BackupKind.MANUAL, 0.0, BackupStatus.SUCCESS)).isEmpty());
        assertTrue(Validation.errors(new CreateBackupRequest(ID, null, BackupKind.MANUAL, 48.7, BackupStatus.FAILED)).isEmpty());
        assertEquals(1, Validation.errors(new CreateBackupRequest(ID, null, BackupKind.MANUAL, -0.1, BackupStatus.SUCCESS)).size());
        assertEquals(1, Validation.errors(new UpdateBackupRequest(null, BackupKind.MANUAL, 20_000_000.0, BackupStatus.SUCCESS)).size());
        assertEquals(4, Validation.errors(new CreateBackupRequest(null, null, null, null, null)).size());
        assertEquals(3, Validation.errors(new UpdateBackupRequest(null, null, null, null)).size());
    }

    @Test
    void leadPhoneNeedsTenToThirteenDigits() {
        for (String phone : new String[] { "(85) 99871-2043", "85998712043", "+55 85 99871-2043", "(85) 3255-4410", "85.99871.2043" }) {
            assertTrue(Validation.errors(lead(phone)).isEmpty(), phone);
        }
        for (String phone : new String[] { "123", "(85) 9871-204", "859987120431234", "telefone", "85 99871 20x3", "(85) 99871-2043 ramal 12" }) {
            assertEquals("Informe o telefone com DDD.", Validation.errors(lead(phone)).get("phone"), phone);
        }
    }

    @Test
    void leadAndPublicLeadNormalizeAndValidateTheSameWay() {
        LeadRequest lead = new LeadRequest("  Ana ", " ANA@X.test ", " Loja ", " Calçados ", " (85) 99871-2043 ", " 1 loja ", null);
        PublicLeadRequest site = new PublicLeadRequest("  Ana ", " ANA@X.test ", " Loja ", " Calçados ", " (85) 99871-2043 ", " 1 loja ");

        assertEquals("ana@x.test", lead.email());
        assertEquals("ana@x.test", site.email());
        assertEquals("(85) 99871-2043", lead.phone());
        assertEquals("1 loja", site.stores());
        assertTrue(Validation.errors(lead).isEmpty());
        assertTrue(Validation.errors(site).isEmpty());
        assertEquals(6, Validation.errors(new PublicLeadRequest(null, null, null, null, null, null)).size());
        assertEquals(6, Validation.errors(new LeadRequest(null, null, null, null, null, null, null)).size());
    }

    @Test
    void leadFieldLengths() {
        Map<String, String> errors = Validation.errors(new PublicLeadRequest("n".repeat(121), "a@x.test", "e".repeat(121), "s".repeat(61), "8".repeat(31), "l".repeat(41)));

        assertEquals(5, errors.size(), errors.toString());
    }

    private static LeadRequest lead(String phone) {
        return new LeadRequest("Ana", "ana@x.test", "Loja", "Calçados", phone, "1 loja", null);
    }
}
