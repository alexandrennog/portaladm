package portaladm_backend_api.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.DTO.ChangePasswordRequest;
import portaladm_backend_api.DTO.LoginRequest;
import portaladm_backend_api.DTO.LoginResponse;
import portaladm_backend_api.dateBase.Model.User;
import portaladm_backend_api.exception.InvalidRequestException;
import portaladm_backend_api.exception.TooManyAttemptsException;
import portaladm_backend_api.exception.UnauthorizedException;
import portaladm_backend_api.support.FakePasswordEncoder;
import portaladm_backend_api.support.FakeUserRepository;
import portaladm_backend_api.support.FakeUserSessionRepository;
import portaladm_backend_api.support.Tokens;
import portaladm_backend_api.support.TestData;
import portaladm_backend_api.utils.CurrentUser;
import portaladm_backend_api.utils.LoginAttemptLimiter;

class AuthServiceTest {

    private static final Duration TTL = Duration.ofHours(12);

    private FakeUserRepository users;
    private FakeUserSessionRepository sessions;
    private FakePasswordEncoder encoder;
    private AuthService service;
    private User ana;

    @BeforeEach
    void setUp() {
        users = new FakeUserRepository();
        sessions = new FakeUserSessionRepository();
        encoder = new FakePasswordEncoder();
        service = new AuthService(users.repository(), sessions.repository(), encoder, new LoginAttemptLimiter(), TTL);
        encoder.encodeCalls = 0; // o construtor gera um hash "isca"
        ana = users.add(TestData.user("Ana", "ana@x.com", "senha1234"));
    }

    private LoginResponse login(String email, String password) {
        return service.login(new LoginRequest(email, password));
    }

    // ---------- login ----------

    @Test
    @DisplayName("login certo devolve token, validade e o usuário, sem senha")
    void loginSucceeds() {
        Instant before = Instant.now();
        LoginResponse response = login("ana@x.com", "senha1234");
        Instant after = Instant.now();

        assertNotNull(response.token());
        assertTrue(response.token().length() >= 43, "256 bits em base64url têm 43 caracteres");
        assertEquals("ana@x.com", response.user().email());
        assertEquals(ana.getId(), response.user().id());
        assertFalse(response.expiresAt().isBefore(before.plus(TTL)));
        assertFalse(response.expiresAt().isAfter(after.plus(TTL)));
        assertEquals(1, sessions.all().size());
        assertEquals(ana.getId(), sessions.all().get(0).getUserId());
    }

    @Test
    @DisplayName("cada login gera um token diferente")
    void tokensAreUnique() {
        String first = login("ana@x.com", "senha1234").token();
        String second = login("ana@x.com", "senha1234").token();

        assertNotEquals(first, second);
        assertEquals(2, sessions.all().size());
    }

    @Test
    @DisplayName("o banco guarda só o hash SHA-256 do token, nunca o token")
    void storesOnlyTheHash() {
        String token = login("ana@x.com", "senha1234").token();

        String stored = sessions.hashOf(sessions.all().get(0));
        assertEquals(Tokens.sha256(token), stored);
        assertNotEquals(token, stored);
        assertEquals(64, stored.length());
    }

    @Test
    @DisplayName("senha errada: 401 e nenhuma sessão criada")
    void wrongPassword() {
        UnauthorizedException error = assertThrows(UnauthorizedException.class, () -> login("ana@x.com", "errada1234"));

        assertEquals("Email ou senha inválidos.", error.getMessage());
        assertEquals(401, error.getStatus().value());
        assertTrue(sessions.all().isEmpty());
    }

    @Test
    @DisplayName("email inexistente dá a mesma resposta e ainda compara com um hash isca")
    void unknownEmailLooksTheSame() {
        encoder.matchesCalls = 0;

        UnauthorizedException error = assertThrows(UnauthorizedException.class, () -> login("ninguem@x.com", "senha1234"));

        assertEquals("Email ou senha inválidos.", error.getMessage());
        assertEquals(1, encoder.matchesCalls, "o tempo de resposta não pode revelar se o email existe");
    }

    @Test
    @DisplayName("senha com mais de 72 bytes é recusada sem chamar o BCrypt")
    void passwordOver72BytesIsRejected() {
        encoder.matchesCalls = 0;

        assertThrows(UnauthorizedException.class, () -> login("ana@x.com", "a".repeat(73)));

        assertEquals(0, encoder.matchesCalls);
    }

    @Test
    @DisplayName("senha de exatamente 72 bytes ainda funciona")
    void passwordOf72BytesWorks() {
        String longPassword = "a".repeat(72);
        users.add(TestData.user("Bia", "bia@x.com", longPassword));

        assertNotNull(login("bia@x.com", longPassword).token());
    }

    @Test
    @DisplayName("depois de 5 erros o login é bloqueado (429), mesmo com a senha certa")
    void locksAfterFiveFailures() {
        for (int i = 0; i < LoginAttemptLimiter.MAX_ATTEMPTS; i++) {
            assertThrows(UnauthorizedException.class, () -> login("ana@x.com", "errada1234"));
        }

        assertThrows(TooManyAttemptsException.class, () -> login("ana@x.com", "senha1234"));
        assertTrue(sessions.all().isEmpty());
    }

    @Test
    @DisplayName("login certo zera a contagem de erros")
    void successResetsFailures() {
        for (int i = 0; i < LoginAttemptLimiter.MAX_ATTEMPTS - 1; i++) {
            assertThrows(UnauthorizedException.class, () -> login("ana@x.com", "errada1234"));
        }
        login("ana@x.com", "senha1234");

        for (int i = 0; i < LoginAttemptLimiter.MAX_ATTEMPTS - 1; i++) {
            assertThrows(UnauthorizedException.class, () -> login("ana@x.com", "errada1234"));
        }
    }

    @Test
    @DisplayName("o login limpa as sessões vencidas")
    void loginPurgesExpiredSessions() {
        login("ana@x.com", "senha1234");

        assertEquals(1, sessions.purgeCalls);
    }

    // ---------- authenticate ----------

    @Test
    @DisplayName("token válido identifica o usuário e a sessão")
    void authenticateValidToken() {
        String token = login("ana@x.com", "senha1234").token();

        CurrentUser current = service.authenticate(token).orElseThrow();

        assertEquals(ana.getId(), current.userId());
        assertEquals(sessions.all().get(0).getId(), current.sessionId());
    }

    @Test
    @DisplayName("a busca usa o hash do token, nunca o token puro")
    void authenticateLooksUpByHash() {
        String token = login("ana@x.com", "senha1234").token();

        service.authenticate(token);

        assertEquals(1, sessions.lookedUpHashes.size());
        assertEquals(Tokens.sha256(token), sessions.lookedUpHashes.get(0));
    }

    @Test
    @DisplayName("token desconhecido não autentica")
    void authenticateUnknownToken() {
        assertTrue(service.authenticate("qualquer-coisa").isEmpty());
    }

    @Test
    @DisplayName("sessão vencida não autentica e é apagada")
    void authenticateExpiredToken() {
        sessions.addWithToken(ana.getId(), "token-velho", Instant.now().minusSeconds(60));

        assertTrue(service.authenticate("token-velho").isEmpty());
        assertTrue(sessions.all().isEmpty(), "a sessão vencida deve ser removida");
    }

    @Test
    @DisplayName("sessão que vence no futuro autentica")
    void authenticateFutureToken() {
        sessions.addWithToken(ana.getId(), "token-novo", Instant.now().plusSeconds(60));

        assertTrue(service.authenticate("token-novo").isPresent());
    }

    // ---------- logout / me ----------

    @Test
    @DisplayName("logout encerra só a sessão usada")
    void logoutRemovesOnlyThatSession() {
        String first = login("ana@x.com", "senha1234").token();
        String second = login("ana@x.com", "senha1234").token();

        service.logout(service.authenticate(first).orElseThrow());

        assertTrue(service.authenticate(first).isEmpty());
        assertTrue(service.authenticate(second).isPresent());
    }

    @Test
    @DisplayName("me devolve o usuário da sessão")
    void meReturnsUser() {
        String token = login("ana@x.com", "senha1234").token();

        assertEquals("Ana", service.me(service.authenticate(token).orElseThrow()).name());
    }

    @Test
    @DisplayName("me com usuário que não existe mais dá 401")
    void meWithMissingUser() {
        CurrentUser ghost = new CurrentUser(UUID.randomUUID(), UUID.randomUUID());

        UnauthorizedException error = assertThrows(UnauthorizedException.class, () -> service.me(ghost));

        assertTrue(error.getMessage().contains("Sessão"));
    }

    // ---------- troca de senha ----------

    private CurrentUser sessionOf(String token) {
        return service.authenticate(token).orElseThrow();
    }

    @Test
    @DisplayName("troca de senha com a senha atual errada é recusada")
    void changePasswordWithWrongCurrent() {
        CurrentUser current = sessionOf(login("ana@x.com", "senha1234").token());

        InvalidRequestException error = assertThrows(InvalidRequestException.class,
                () -> service.changePassword(current, new ChangePasswordRequest("errada", "novasenha99")));

        assertTrue(error.getMessage().contains("atual está incorreta"));
        assertEquals("enc:senha1234", ana.getPasswordHash());
    }

    @Test
    @DisplayName("a nova senha não pode ser igual à atual")
    void changePasswordToTheSame() {
        CurrentUser current = sessionOf(login("ana@x.com", "senha1234").token());

        InvalidRequestException error = assertThrows(InvalidRequestException.class,
                () -> service.changePassword(current, new ChangePasswordRequest("senha1234", "senha1234")));

        assertTrue(error.getMessage().contains("diferente"));
    }

    @Test
    @DisplayName("troca de senha: grava o novo hash e encerra as outras sessões")
    void changePasswordRevokesOtherSessions() {
        String tokenA = login("ana@x.com", "senha1234").token();
        String tokenB = login("ana@x.com", "senha1234").token();
        CurrentUser current = sessionOf(tokenA);

        service.changePassword(current, new ChangePasswordRequest("senha1234", "novasenha99"));

        assertEquals("enc:novasenha99", ana.getPasswordHash());
        assertEquals(1, sessions.revokedOthers.size());
        assertEquals(ana.getId(), sessions.revokedOthers.get(0)[0]);
        assertEquals(current.sessionId(), sessions.revokedOthers.get(0)[1]);
        assertTrue(service.authenticate(tokenA).isPresent(), "a sessão atual continua");
        assertTrue(service.authenticate(tokenB).isEmpty(), "as outras caem");
    }

    @Test
    @DisplayName("depois da troca, só a senha nova entra")
    void onlyNewPasswordWorks() {
        CurrentUser current = sessionOf(login("ana@x.com", "senha1234").token());
        service.changePassword(current, new ChangePasswordRequest("senha1234", "novasenha99"));

        assertThrows(UnauthorizedException.class, () -> login("ana@x.com", "senha1234"));
        assertNotNull(login("ana@x.com", "novasenha99").token());
    }

    @Test
    @DisplayName("errar a senha atual muitas vezes também é bloqueado")
    void changePasswordIsRateLimited() {
        CurrentUser current = sessionOf(login("ana@x.com", "senha1234").token());
        ChangePasswordRequest wrong = new ChangePasswordRequest("errada", "novasenha99");

        for (int i = 0; i < LoginAttemptLimiter.MAX_ATTEMPTS; i++) {
            assertThrows(InvalidRequestException.class, () -> service.changePassword(current, wrong));
        }

        assertThrows(TooManyAttemptsException.class, () -> service.changePassword(current, wrong));
    }

    @Test
    @DisplayName("troca de senha de usuário que não existe mais dá 401")
    void changePasswordForMissingUser() {
        CurrentUser ghost = new CurrentUser(UUID.randomUUID(), UUID.randomUUID());

        assertThrows(UnauthorizedException.class,
                () -> service.changePassword(ghost, new ChangePasswordRequest("a", "novasenha99")));
    }
}
