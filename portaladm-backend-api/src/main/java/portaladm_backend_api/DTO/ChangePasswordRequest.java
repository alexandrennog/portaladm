package portaladm_backend_api.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import portaladm_backend_api.utils.validation.MaxBytes;

/** Corpo do PUT /api/v1/auth/password. */
public record ChangePasswordRequest(
        @NotBlank(message = "Informe a senha atual.")
        @Size(max = 200, message = "A senha atual pode ter no máximo 200 caracteres.")
        String currentPassword,

        @NotBlank(message = "Informe a nova senha.")
        @Size(min = 8, max = 72, message = "A nova senha deve ter de 8 a 72 caracteres.")
        @MaxBytes(value = 72, message = "A nova senha é longa demais (máximo de 72 bytes).")
        String newPassword) {
}
