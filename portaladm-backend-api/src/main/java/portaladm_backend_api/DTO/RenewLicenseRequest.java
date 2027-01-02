package portaladm_backend_api.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Corpo do POST /api/v1/licenses/{id}/renew: quantos meses somar à validade. */
public record RenewLicenseRequest(
        @NotNull(message = "Informe por quantos meses renovar.")
        @Min(value = 1, message = "Renove por pelo menos 1 mês.")
        @Max(value = 60, message = "Renove por no máximo 60 meses.")
        Integer months) {
}
