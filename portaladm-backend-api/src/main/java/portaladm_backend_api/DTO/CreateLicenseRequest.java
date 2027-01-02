package portaladm_backend_api.DTO;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import portaladm_backend_api.dateBase.Model.LicensePlan;

/** Corpo do POST /api/v1/licenses. A chave é gerada pela API. */
public record CreateLicenseRequest(
        @NotNull(message = "Selecione o cliente.")
        UUID customerId,

        @NotNull(message = "Selecione o plano.")
        LicensePlan plan,

        @NotNull(message = "Informe o limite de terminais.")
        @Min(value = 1, message = "O limite de terminais deve ser de pelo menos 1.")
        @Max(value = 1000, message = "O limite de terminais pode ser de no máximo 1000.")
        Integer terminalLimit,

        @NotNull(message = "Informe a validade.")
        LocalDate expiresAt) {
}
