package portaladm_backend_api.DTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.support.Validation;

class UpdateUserRequestTest {

    @Test
    @DisplayName("normaliza nome e email")
    void normalizes() {
        UpdateUserRequest request = new UpdateUserRequest("  Ana ", " ANA@X.com ");

        assertEquals("Ana", request.name());
        assertEquals("ana@x.com", request.email());
    }

    @Test
    @DisplayName("aceita nulos e a validação aponta os dois campos")
    void nulls() {
        var errors = Validation.errors(new UpdateUserRequest(null, null));

        assertEquals("Informe o nome.", errors.get("name"));
        assertEquals("Informe o email.", errors.get("email"));
    }

    @Test
    @DisplayName("dados corretos e limites")
    void validAndLimits() {
        assertTrue(Validation.errors(new UpdateUserRequest("Ana", "ana@x.com")).isEmpty());
        assertTrue(Validation.errors(new UpdateUserRequest("a".repeat(121), "ana@x.com")).containsKey("name"));
        assertEquals("Informe um email válido.", Validation.errors(new UpdateUserRequest("Ana", "ana")).get("email"));
    }
}
