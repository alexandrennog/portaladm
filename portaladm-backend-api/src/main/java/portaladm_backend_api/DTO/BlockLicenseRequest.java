package portaladm_backend_api.DTO;

import jakarta.validation.constraints.NotNull;

/** Corpo do PATCH /api/v1/licenses/{id}: {@code {"blocked": true}} bloqueia, {@code false} desbloqueia. */
public record BlockLicenseRequest(
        @NotNull(message = "Informe se a licença fica bloqueada.")
        Boolean blocked) {
}
