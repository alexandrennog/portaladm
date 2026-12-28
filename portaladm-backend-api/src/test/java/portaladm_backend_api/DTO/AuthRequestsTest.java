package portaladm_backend_api.DTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.support.Validation;

class AuthRequestsTest {

    // ---------- LoginRequest ----------

    @Test
    @DisplayName("login: email sem espaços e em minúsculas, senha intacta")
    void loginNormalizesEmailOnly() {
        LoginRequest request = new LoginRequest("  ANA@Loja.com ", " minha senha ");

        assertEquals("ana@loja.com", request.email());
        assertEquals(" minha senha ", request.password());
    }

    @Test
    @DisplayName("login: nulos e em branco são recusados")
    void loginRequiresBothFields() {
        assertNull(new LoginRequest(null, null).email());
        assertEquals(2, Validation.errors(new LoginRequest(null, null)).size());
        assertEquals("Informe o email.", Validation.errors(new LoginRequest("  ", "x")).get("email"));
        assertEquals("Informe a senha.", Validation.errors(new LoginRequest("a@b.com", "   ")).get("password"));
    }

    @Test
    @DisplayName("login: não exige formato de email nem tamanho mínimo de senha (só limita o máximo)")
    void loginOnlyCapsLength() {
        assertTrue(Validation.errors(new LoginRequest("qualquer", "x")).isEmpty());
        assertTrue(Validation.errors(new LoginRequest("a".repeat(201), "x")).containsKey("email"));
        assertTrue(Validation.errors(new LoginRequest("a@b.com", "x".repeat(201))).containsKey("password"));
        assertTrue(Validation.errors(new LoginRequest("a@b.com", "x".repeat(200))).isEmpty());
    }

    // ---------- ChangePasswordRequest ----------

    @Test
    @DisplayName("troca de senha: dados corretos")
    void changePasswordValid() {
        assertTrue(Validation.errors(new ChangePasswordRequest("atual", "novasenha99")).isEmpty());
    }

    @Test
    @DisplayName("troca de senha: campos obrigatórios")
    void changePasswordRequired() {
        var errors = Validation.errors(new ChangePasswordRequest("", null));

        assertEquals("Informe a senha atual.", errors.get("currentPassword"));
        assertEquals("Informe a nova senha.", errors.get("newPassword"));
    }

    @Test
    @DisplayName("troca de senha: a nova vai de 8 a 72 caracteres e 72 bytes")
    void changePasswordNewLimits() {
        assertEquals("A nova senha deve ter de 8 a 72 caracteres.", Validation.errors(new ChangePasswordRequest("a", "curta")).get("newPassword"));
        assertTrue(Validation.errors(new ChangePasswordRequest("a", "x".repeat(73))).containsKey("newPassword"));
        assertTrue(Validation.errors(new ChangePasswordRequest("a", "ã".repeat(36))).isEmpty());
        assertTrue(Validation.errors(new ChangePasswordRequest("a", "ã".repeat(37))).containsKey("newPassword"));
    }

    // ---------- LoginResponse ----------

    @Test
    @DisplayName("a resposta de login não tem campo de senha")
    void loginResponseHasNoPasswordField() {
        for (var component : LoginResponse.class.getRecordComponents()) {
            assertTrue(!component.getName().toLowerCase().contains("password"), component.getName());
        }
        for (var component : UserResponse.class.getRecordComponents()) {
            assertTrue(!component.getName().toLowerCase().contains("password") && !component.getName().toLowerCase().contains("hash"), component.getName());
        }
    }
}
