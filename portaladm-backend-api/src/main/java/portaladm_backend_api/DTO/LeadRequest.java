package portaladm_backend_api.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import portaladm_backend_api.dateBase.Model.LeadStatus;
import portaladm_backend_api.utils.Text;
import portaladm_backend_api.utils.validation.PhoneBr;

/**
 * Corpo do POST /api/v1/leads e do PUT /api/v1/leads/{id} (uso do painel).
 * {@code status} é opcional: no cadastro começa como "new"; na edição fica como estava.
 */
public record LeadRequest(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres.")
        String name,

        @NotBlank(message = "Informe o email.")
        @Email(message = "Informe um email válido.")
        @Size(max = 200, message = "O email pode ter no máximo 200 caracteres.")
        String email,

        @NotBlank(message = "Informe a empresa.")
        @Size(max = 120, message = "A empresa pode ter no máximo 120 caracteres.")
        String company,

        @NotBlank(message = "Informe o segmento.")
        @Size(max = 60, message = "O segmento pode ter no máximo 60 caracteres.")
        String segment,

        @NotBlank(message = "Informe o telefone.")
        @Size(max = 30, message = "O telefone pode ter no máximo 30 caracteres.")
        @PhoneBr
        String phone,

        @NotBlank(message = "Informe a quantidade de lojas.")
        @Size(max = 40, message = "A quantidade de lojas pode ter no máximo 40 caracteres.")
        String stores,

        LeadStatus status) {

    public LeadRequest {
        name = Text.strip(name);
        email = Text.email(email);
        company = Text.strip(company);
        segment = Text.strip(segment);
        phone = Text.strip(phone);
        stores = Text.strip(stores);
    }
}
