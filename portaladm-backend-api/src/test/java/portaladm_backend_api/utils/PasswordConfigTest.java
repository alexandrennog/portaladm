package portaladm_backend_api.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordConfigTest {

    private final PasswordEncoder encoder = new PasswordConfig().passwordEncoder();

    @Test
    @DisplayName("o hash tem o formato do BCrypt e não contém a senha")
    void hashFormat() {
        String hash = encoder.encode("senha1234");

        assertTrue(hash.startsWith("$2"), hash);
        assertEquals(60, hash.length());
        assertFalse(hash.contains("senha1234"));
    }

    @Test
    @DisplayName("a mesma senha gera hashes diferentes (sal) e todos conferem")
    void saltedAndMatches() {
        String first = encoder.encode("senha1234");
        String second = encoder.encode("senha1234");

        assertNotEquals(first, second);
        assertTrue(encoder.matches("senha1234", first));
        assertTrue(encoder.matches("senha1234", second));
    }

    @Test
    @DisplayName("senha errada não confere")
    void wrongPassword() {
        assertFalse(encoder.matches("outra-senha", encoder.encode("senha1234")));
    }
}
