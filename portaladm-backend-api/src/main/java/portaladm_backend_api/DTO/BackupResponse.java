package portaladm_backend_api.DTO;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import portaladm_backend_api.dateBase.Model.Backup;
import portaladm_backend_api.dateBase.Model.BackupKind;
import portaladm_backend_api.dateBase.Model.BackupStatus;
import portaladm_backend_api.utils.Text;

/** {@code at} está no fuso da API. */
public record BackupResponse(
        UUID id,
        UUID customerId,
        String customerName,
        LocalDateTime at,
        BackupKind kind,
        double sizeMb,
        BackupStatus status) {

    public static BackupResponse from(Backup backup, ZoneId zone) {
        return new BackupResponse(
                backup.getId(),
                backup.getCustomer().getId(),
                backup.getCustomer().getName(),
                Text.local(backup.getPerformedAt(), zone),
                backup.getKind(),
                backup.getSizeMb(),
                backup.getStatus());
    }
}
