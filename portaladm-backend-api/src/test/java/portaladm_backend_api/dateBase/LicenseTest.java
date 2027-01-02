package portaladm_backend_api.dateBase;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import portaladm_backend_api.dateBase.Model.Customer;
import portaladm_backend_api.dateBase.Model.License;
import portaladm_backend_api.dateBase.Model.LicensePlan;
import portaladm_backend_api.dateBase.Model.LicenseStatus;

class LicenseTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 2);

    private static License license(LocalDate expiresAt) {
        Customer customer = new Customer("Aurora", "Fortaleza", "Marina", "a@a.test", TODAY);
        return new License("NSC-0000-0000-0000-0000", customer, LicensePlan.BASICO, 1, expiresAt);
    }

    @Test
    void statusFollowsTheExpiryDate() {
        assertEquals(LicenseStatus.ACTIVE, license(TODAY.plusDays(31)).statusOn(TODAY));
        assertEquals(LicenseStatus.EXPIRING, license(TODAY.plusDays(30)).statusOn(TODAY));
        assertEquals(LicenseStatus.EXPIRING, license(TODAY.plusDays(1)).statusOn(TODAY));
        assertEquals(LicenseStatus.EXPIRING, license(TODAY).statusOn(TODAY));
        assertEquals(LicenseStatus.EXPIRED, license(TODAY.minusDays(1)).statusOn(TODAY));
        assertEquals(LicenseStatus.EXPIRED, license(TODAY.minusYears(3)).statusOn(TODAY));
    }

    @Test
    void theSameLicenseChangesStatusAsTimePasses() {
        License license = license(LocalDate.of(2027, 3, 1));

        assertEquals(LicenseStatus.ACTIVE, license.statusOn(LocalDate.of(2027, 1, 29)));
        assertEquals(LicenseStatus.EXPIRING, license.statusOn(LocalDate.of(2027, 1, 30)));
        assertEquals(LicenseStatus.EXPIRING, license.statusOn(LocalDate.of(2027, 3, 1)));
        assertEquals(LicenseStatus.EXPIRED, license.statusOn(LocalDate.of(2027, 3, 2)));
    }

    @Test
    void blockedBeatsEveryOtherStatus() {
        for (LocalDate expiry : new LocalDate[] { TODAY.plusYears(1), TODAY.plusDays(5), TODAY.minusDays(5) }) {
            License license = license(expiry);
            license.setBlocked(true);
            assertEquals(LicenseStatus.BLOCKED, license.statusOn(TODAY));
            license.setBlocked(false);
            assertEquals(expiry.isBefore(TODAY) ? LicenseStatus.EXPIRED : license.statusOn(TODAY), license.statusOn(TODAY));
        }
    }

    @Test
    void renewAddsMonthsToAnActiveLicense() {
        License license = license(LocalDate.of(2027, 8, 14));

        license.renew(12, TODAY);

        assertEquals(LocalDate.of(2028, 8, 14), license.getExpiresAt());
    }

    @Test
    void renewOfAnExpiredLicenseStartsToday() {
        License license = license(LocalDate.of(2026, 6, 1));

        license.renew(6, TODAY);

        assertEquals(LocalDate.of(2027, 7, 2), license.getExpiresAt());
    }

    @Test
    void renewOfALicenseThatExpiresTodayKeepsTheDate() {
        License license = license(TODAY);

        license.renew(1, TODAY);

        assertEquals(LocalDate.of(2027, 2, 2), license.getExpiresAt());
    }

    @Test
    void renewClampsTheEndOfTheMonth() {
        License license = license(LocalDate.of(2027, 1, 31));

        license.renew(1, TODAY);

        assertEquals(LocalDate.of(2027, 2, 28), license.getExpiresAt());
    }
}
