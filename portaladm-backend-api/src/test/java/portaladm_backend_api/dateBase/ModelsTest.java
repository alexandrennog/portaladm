package portaladm_backend_api.dateBase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.dateBase.Model.User;
import portaladm_backend_api.dateBase.Model.UserSession;

class ModelsTest {

    @Test
    @DisplayName("User novo guarda os dados e ainda não tem id nem data (quem preenche é o JPA)")
    void newUser() {
        User user = new User("Ana", "ana@x.com", "hash");

        assertEquals("Ana", user.getName());
        assertEquals("ana@x.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertNull(user.getId());
        assertNull(user.getCreatedAt());
    }

    @Test
    @DisplayName("User.update muda nome e email e deixa a senha em paz")
    void updateKeepsPassword() {
        User user = new User("Ana", "ana@x.com", "hash");

        user.update("Ana Maria", "maria@x.com");

        assertEquals("Ana Maria", user.getName());
        assertEquals("maria@x.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
    }

    @Test
    @DisplayName("User.changePasswordHash troca só o hash")
    void changePasswordHash() {
        User user = new User("Ana", "ana@x.com", "hash");

        user.changePasswordHash("novo-hash");

        assertEquals("novo-hash", user.getPasswordHash());
        assertEquals("Ana", user.getName());
    }

    @Test
    @DisplayName("sessão vence exatamente no instante de expiração")
    void sessionExpiry() {
        Instant now = Instant.parse("2026-12-28T12:00:00Z");

        assertTrue(new UserSession(UUID.randomUUID(), "h", now, now.minusSeconds(1)).isExpired(now));
        assertTrue(new UserSession(UUID.randomUUID(), "h", now, now).isExpired(now), "no instante exato já venceu");
        assertFalse(new UserSession(UUID.randomUUID(), "h", now, now.plusSeconds(1)).isExpired(now));
    }

    @Test
    @DisplayName("sessão guarda o dono e a validade")
    void sessionData() {
        UUID userId = UUID.randomUUID();
        Instant expires = Instant.parse("2026-12-29T00:00:00Z");

        UserSession session = new UserSession(userId, "h", Instant.now(), expires);

        assertEquals(userId, session.getUserId());
        assertEquals(expires, session.getExpiresAt());
    }
}
