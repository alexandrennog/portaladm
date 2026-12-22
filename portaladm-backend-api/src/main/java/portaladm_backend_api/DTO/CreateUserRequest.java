package portaladm_backend_api.DTO;

import java.util.Locale;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import portaladm_backend_api.utils.validation.MaxBytes;

/** Corpo do POST /api/v1/user. */
public record CreateUserRequest(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres.")
        String name,

        @NotBlank(message = "Informe o email.")
        @Email(message = "Informe um email válido.")
        @Size(max = 200, message = "O email pode ter no máximo 200 caracteres.")
        String email,

        // O BCrypt só lê os primeiros 72 bytes, por isso o limite é em bytes, além dos caracteres.
        @NotBlank(message = "Informe a senha.")
        @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres.")
        @MaxBytes(value = 72, message = "A senha pode ter no máximo 72 bytes (acentos e emojis ocupam mais de 1).")
        String password) {

    /**
     * Normaliza antes da validação: nome e email sem espaços nas pontas e email em minúsculas
     * (assim "Ana@X.com" e "ana@x.com" são o mesmo usuário). A senha nunca é alterada.
     */
    public CreateUserRequest {
        name = name == null ? null : name.strip();
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }
}
