package portaladm_backend_api.DTO;

import java.util.Locale;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo do PUT /api/v1/user/{id}. A senha não muda aqui. */
public record UpdateUserRequest(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres.")
        String name,

        @NotBlank(message = "Informe o email.")
        @Email(message = "Informe um email válido.")
        @Size(max = 200, message = "O email pode ter no máximo 200 caracteres.")
        String email) {

    /** Mesma normalização do CreateUserRequest: sem espaços nas pontas e email em minúsculas. */
    public UpdateUserRequest {
        name = name == null ? null : name.strip();
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }
}
