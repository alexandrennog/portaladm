package portaladm_backend_api.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import portaladm_backend_api.Service.AuthService;
import portaladm_backend_api.dateBase.Model.User;
import portaladm_backend_api.support.FakeHttp;
import portaladm_backend_api.support.FakePasswordEncoder;
import portaladm_backend_api.support.FakeUserRepository;
import portaladm_backend_api.support.FakeUserSessionRepository;
import portaladm_backend_api.support.TestData;

class BearerTokenFilterTest {

    private FakeUserSessionRepository sessions;
    private BearerTokenFilter filter;
    private User ana;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        FakeUserRepository users = new FakeUserRepository();
        sessions = new FakeUserSessionRepository();
        filter = new BearerTokenFilter(new AuthService(users.repository(), sessions.repository(), new FakePasswordEncoder(),
                new LoginAttemptLimiter(), Duration.ofHours(1)));
        ana = users.add(TestData.user("Ana", "ana@x.com", "senha1234"));
        sessions.addWithToken(ana.getId(), "token-valido", Instant.now().plusSeconds(600));
    }

    private Authentication run(FakeHttp http) throws Exception {
        filter.doFilterInternal(http.request(), http.response(), http.chain());
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Test
    @DisplayName("token válido: o usuário vira o principal da autenticação, com papel ADMIN")
    void validToken() throws Exception {
        FakeHttp http = new FakeHttp("GET", "/api/v1/user").header("Authorization", "Bearer token-valido");

        Authentication authentication = run(http);

        assertNotNull(authentication);
        assertTrue(authentication.isAuthenticated());
        CurrentUser principal = (CurrentUser) authentication.getPrincipal();
        assertEquals(ana.getId(), principal.userId());
        assertTrue(authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
        assertEquals(1, http.chainCalls, "o pedido segue para o resto da cadeia");
    }

    @Test
    @DisplayName("o esquema Bearer não diferencia maiúsculas")
    void schemeIsCaseInsensitive() throws Exception {
        assertNotNull(run(new FakeHttp("GET", "/x").header("Authorization", "bearer token-valido")));
        SecurityContextHolder.clearContext();
        assertNotNull(run(new FakeHttp("GET", "/x").header("Authorization", "BEARER token-valido")));
    }

    @Test
    @DisplayName("sem cabeçalho: segue anônimo (quem responde 401 é o SecurityConfig)")
    void withoutHeaderStaysAnonymous() throws Exception {
        FakeHttp http = new FakeHttp("GET", "/api/v1/user");

        assertNull(run(http));
        assertEquals(1, http.chainCalls, "o filtro nunca barra o pedido sozinho");
    }

    @Test
    @DisplayName("token inválido, sem esquema, vazio ou outro esquema: segue anônimo")
    void invalidHeadersStayAnonymous() throws Exception {
        for (String value : new String[] { "Bearer outro-token", "token-valido", "Bearer ", "Bearer    ", "Basic token-valido", "Bearer" }) {
            SecurityContextHolder.clearContext();
            FakeHttp http = new FakeHttp("GET", "/api/v1/user").header("Authorization", value);

            assertNull(run(http), "não deveria autenticar: '" + value + "'");
            assertEquals(1, http.chainCalls);
        }
    }

    @Test
    @DisplayName("token gigante é ignorado sem nem consultar o banco")
    void hugeTokenSkipsLookup() throws Exception {
        assertNull(run(new FakeHttp("GET", "/x").header("Authorization", "Bearer " + "a".repeat(201))));

        assertTrue(sessions.lookedUpHashes.isEmpty());
    }

    @Test
    @DisplayName("sessão vencida: segue anônimo")
    void expiredSession() throws Exception {
        sessions.addWithToken(ana.getId(), "vencido", Instant.now().minusSeconds(1));

        assertNull(run(new FakeHttp("GET", "/x").header("Authorization", "Bearer vencido")));
    }
}
