package portaladm_backend_api.DTO;

import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import portaladm_backend_api.dateBase.Model.BackupKind;
import portaladm_backend_api.dateBase.Model.BackupStatus;

/** Corpo do PUT /api/v1/backups/{id}. O cliente não muda; {@code at} ausente mantém o horário. */
public record UpdateBackupRequest(
        LocalDateTime at,

        @NotNull(message = "Selecione o tipo.")
        BackupKind kind,

        @NotNull(message = "Informe o tamanho em MB.")
        @DecimalMin(value = "0.0", message = "O tamanho não pode ser negativo.")
        @DecimalMax(value = "10000000.0", message = "O tamanho informado é grande demais.")
        Double sizeMb,

        @NotNull(message = "Selecione a situação.")
        BackupStatus status) {
}
