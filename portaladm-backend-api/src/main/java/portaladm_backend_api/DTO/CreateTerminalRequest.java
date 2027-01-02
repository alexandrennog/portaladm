package portaladm_backend_api.DTO;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import portaladm_backend_api.utils.Text;

/** Corpo do POST /api/v1/terminals. */
public record CreateTerminalRequest(
        @NotNull(message = "Selecione o cliente.")
        UUID customerId,

        @NotBlank(message = "Informe a loja.")
        @Size(max = 120, message = "A loja pode ter no máximo 120 caracteres.")
        String store,

        @NotBlank(message = "Informe o nome do terminal.")
        @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres.")
        String name,

        @NotBlank(message = "Informe a versão instalada.")
        @Pattern(regexp = "^[0-9A-Za-z.+_-]{1,30}$", message = "Use a versão no formato 1.8.2 (até 30 letras, números, ponto ou traço).")
        String version) {

    public CreateTerminalRequest {
        store = Text.strip(store);
        name = Text.strip(name);
        version = Text.strip(version);
    }
}
