package portaladm_backend_api.DTO;

import jakarta.validation.constraints.NotNull;
import portaladm_backend_api.dateBase.Model.LeadStatus;

/** Corpo do PATCH /api/v1/leads/{id}: {@code {"status": "contacted"}}. */
public record LeadStatusRequest(
        @NotNull(message = "Informe a situação.")
        LeadStatus status) {
}
