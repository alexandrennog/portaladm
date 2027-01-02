package portaladm_backend_api.DTO;

import java.time.LocalDate;
import java.util.UUID;

import portaladm_backend_api.dateBase.Model.License;
import portaladm_backend_api.dateBase.Model.LicensePlan;
import portaladm_backend_api.dateBase.Model.LicenseStatus;

/** {@code status} sai calculado para o dia de hoje: active, expiring (até 30 dias), expired ou blocked. */
public record LicenseResponse(
        UUID id,
        String key,
        UUID customerId,
        String customerName,
        LicensePlan plan,
        int terminalLimit,
        LocalDate expiresAt,
        LicenseStatus status,
        boolean blocked) {

    public static LicenseResponse from(License license, LocalDate today) {
        return new LicenseResponse(
                license.getId(),
                license.getLicenseKey(),
                license.getCustomer().getId(),
                license.getCustomer().getName(),
                license.getPlan(),
                license.getTerminalLimit(),
                license.getExpiresAt(),
                license.statusOn(today),
                license.isBlocked());
    }
}
