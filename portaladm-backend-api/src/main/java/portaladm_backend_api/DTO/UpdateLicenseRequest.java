package portaladm_backend_api.DTO;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import portaladm_backend_api.dateBase.Model.LicensePlan;

/** Corpo do PUT /api/v1/licenses/{id}. Cliente e chave não mudam; o bloqueio tem a própria rota (PATCH). */
public record UpdateLicenseRequest(
        @NotNull(message = "Selecione o plano.")
        LicensePlan plan,

        @NotNull(message = "Informe o limite de terminais.")
        @Min(value = 1, message = "O limite de terminais deve ser de pelo menos 1.")
        @Max(value = 1000, message = "O limite de terminais pode ser de no máximo 1000.")
        Integer terminalLimit,

        @NotNull(message = "Informe a validade.")
        LocalDate expiresAt) {
}
