package portaladm_backend_api.DTO;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import portaladm_backend_api.utils.Text;

/**
 * Corpo do POST /api/v1/customers e do PUT /api/v1/customers/{id}.
 * {@code since} é opcional: se não vier, é hoje (no cadastro) ou fica como estava (na edição).
 */
public record CustomerRequest(
        @NotBlank(message = "Informe o nome da empresa.")
        @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres.")
        String name,

        @NotBlank(message = "Informe a cidade.")
        @Size(max = 100, message = "A cidade pode ter no máximo 100 caracteres.")
        String city,

        @NotBlank(message = "Informe o contato.")
        @Size(max = 120, message = "O contato pode ter no máximo 120 caracteres.")
        String contact,

        @NotBlank(message = "Informe o email.")
        @Email(message = "Informe um email válido.")
        @Size(max = 200, message = "O email pode ter no máximo 200 caracteres.")
        String email,

        LocalDate since) {

    public CustomerRequest {
        name = Text.strip(name);
        city = Text.strip(city);
        contact = Text.strip(contact);
        email = Text.email(email);
    }
}
