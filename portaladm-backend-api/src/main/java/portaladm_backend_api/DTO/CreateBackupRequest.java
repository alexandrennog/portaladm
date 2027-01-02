package portaladm_backend_api.DTO;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import portaladm_backend_api.dateBase.Model.BackupKind;
import portaladm_backend_api.dateBase.Model.BackupStatus;

/**
 * Corpo do POST /api/v1/backups. {@code at} é o horário do backup no fuso da API
 * (ex.: "2026-12-17T17:56"); se não vier, vale o momento do cadastro.
 */
public record CreateBackupRequest(
        @NotNull(message = "Selecione o cliente.")
        UUID customerId,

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
