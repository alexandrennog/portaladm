package portaladm_backend_api.DTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.support.Validation;

class CreateUserRequestTest {

    @Test
    @DisplayName("tira espaços do nome e do email e põe o email em minúsculas")
    void normalizes() {
        CreateUserRequest request = new CreateUserRequest("  Ana Souza ", "  ANA@Loja.COM ", "senha1234");

        assertEquals("Ana Souza", request.name());
        assertEquals("ana@loja.com", request.email());
    }

    @Test
    @DisplayName("não mexe na senha (espaços e maiúsculas fazem parte dela)")
    void keepsPasswordUntouched() {
        assertEquals("  Senha Forte  ", new CreateUserRequest("Ana", "ana@x.com", "  Senha Forte  ").password());
    }

    @Test
    @DisplayName("aceita campos nulos sem quebrar (a validação cuida deles)")
    void nullsDoNotBreak() {
        CreateUserRequest request = new CreateUserRequest(null, null, null);

        assertNull(request.name());
        assertNull(request.email());
        assertEquals(3, Validation.errors(request).size());
    }

    @Test
    @DisplayName("dados corretos não têm erro")
    void validData() {
        assertTrue(Validation.errors(new CreateUserRequest("Ana", "ana@x.com", "senha1234")).isEmpty());
    }

    @Test
    @DisplayName("campos em branco são recusados")
    void blankFields() {
        var errors = Validation.errors(new CreateUserRequest("   ", "", "        "));

        assertEquals("Informe o nome.", errors.get("name"));
        assertEquals("Informe o email.", errors.get("email"));
        assertTrue(errors.containsKey("password"));
    }

    @Test
    @DisplayName("email inválido é recusado")
    void invalidEmail() {
        assertEquals("Informe um email válido.", Validation.errors(new CreateUserRequest("Ana", "isso-nao-e-email", "senha1234")).get("email"));
        assertEquals("Informe um email válido.", Validation.errors(new CreateUserRequest("Ana", "ana@", "senha1234")).get("email"));
    }

    @Test
    @DisplayName("limites de tamanho: nome 120, email 200, senha de 8 a 72")
    void sizeLimits() {
        assertTrue(Validation.errors(new CreateUserRequest("a".repeat(120), "ana@x.com", "senha1234")).isEmpty());
        assertTrue(Validation.errors(new CreateUserRequest("a".repeat(121), "ana@x.com", "senha1234")).containsKey("name"));
        assertTrue(Validation.errors(new CreateUserRequest("Ana", "a".repeat(195) + "@x.com", "senha1234")).containsKey("email"));
        assertTrue(Validation.errors(new CreateUserRequest("Ana", "ana@x.com", "1234567")).containsKey("password"));
        assertTrue(Validation.errors(new CreateUserRequest("Ana", "ana@x.com", "12345678")).isEmpty());
        assertTrue(Validation.errors(new CreateUserRequest("Ana", "ana@x.com", "a".repeat(72))).isEmpty());
        assertTrue(Validation.errors(new CreateUserRequest("Ana", "ana@x.com", "a".repeat(73))).containsKey("password"));
    }

    @Test
    @DisplayName("a senha é limitada em 72 BYTES: acentos contam mais")
    void passwordByteLimit() {
        assertTrue(Validation.errors(new CreateUserRequest("Ana", "ana@x.com", "ã".repeat(36))).isEmpty(), "36 x 2 bytes = 72");
        assertTrue(Validation.errors(new CreateUserRequest("Ana", "ana@x.com", "ã".repeat(37))).containsKey("password"), "37 x 2 bytes = 74");
    }
}
