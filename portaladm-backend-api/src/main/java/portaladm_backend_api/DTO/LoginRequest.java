package portaladm_backend_api.DTO;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo do POST /api/v1/auth/login. */
public record LoginRequest(
        @NotBlank(message = "Informe o email.")
        @Size(max = 200, message = "O email pode ter no máximo 200 caracteres.")
        String email,

        @NotBlank(message = "Informe a senha.")
        @Size(max = 200, message = "A senha pode ter no máximo 200 caracteres.")
        String password) {

    /** Mesma normalização do cadastro: sem espaços nas pontas e email em minúsculas. Senha intacta. */
    public LoginRequest {
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }
}
