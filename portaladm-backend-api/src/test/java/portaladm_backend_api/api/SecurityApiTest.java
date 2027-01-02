package portaladm_backend_api.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import portaladm_backend_api.support.Json;

/** A cadeia do Spring Security de verdade: o que é público, o que exige login e como o erro sai. */
class SecurityApiTest extends ApiTestBase {

    private static final String ID = UUID.randomUUID().toString();

    /** Toda rota protegida do sistema, em todos os verbos. Se alguém criar uma rota e esquecer de protegê-la, a nova já nasce coberta pelo anyRequest(). */
    private List<MockHttpServletRequestBuilder> protectedRequests() {
        return List.of(
                get("/api/v1/auth/me"),
                post("/api/v1/auth/logout"),
                put("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/v1/user"),
                post("/api/v1/user").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/v1/user/" + ID),
                put("/api/v1/user/" + ID).contentType(MediaType.APPLICATION_JSON).content("{}"),
                delete("/api/v1/user/" + ID),
                get("/api/v1/customers"),
                post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/v1/customers/" + ID),
                put("/api/v1/customers/" + ID).contentType(MediaType.APPLICATION_JSON).content("{}"),
                delete("/api/v1/customers/" + ID),
                get("/api/v1/licenses"),
                post("/api/v1/licenses").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/v1/licenses/" + ID),
                put("/api/v1/licenses/" + ID).contentType(MediaType.APPLICATION_JSON).content("{}"),
                patch("/api/v1/licenses/" + ID).contentType(MediaType.APPLICATION_JSON).content("{}"),
                post("/api/v1/licenses/" + ID + "/renew").contentType(MediaType.APPLICATION_JSON).content("{}"),
                delete("/api/v1/licenses/" + ID),
                get("/api/v1/terminals"),
                post("/api/v1/terminals").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/v1/terminals/" + ID),
                put("/api/v1/terminals/" + ID).contentType(MediaType.APPLICATION_JSON).content("{}"),
                delete("/api/v1/terminals/" + ID),
                get("/api/v1/backups"),
                post("/api/v1/backups").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/v1/backups/" + ID),
                put("/api/v1/backups/" + ID).contentType(MediaType.APPLICATION_JSON).content("{}"),
                delete("/api/v1/backups/" + ID),
                get("/api/v1/leads"),
                post("/api/v1/leads").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/v1/leads/" + ID),
                put("/api/v1/leads/" + ID).contentType(MediaType.APPLICATION_JSON).content("{}"),
                patch("/api/v1/leads/" + ID).contentType(MediaType.APPLICATION_JSON).content("{}"),
                delete("/api/v1/leads/" + ID),
                // Rotas que não existem também pedem login (não vazam quais existem).
                get("/api/v1/nao-existe"),
                get("/actuator/env"));
    }

    @Test
    void everyProtectedRouteRejectsRequestsWithoutToken() throws Exception {
        for (MockHttpServletRequestBuilder request : protectedRequests()) {
            mvc.perform(request)
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string("WWW-Authenticate", "Bearer"))
                    .andExpect(jsonPath("$.title").value("Não autenticado"));
        }
    }

    @Test
    void everyProtectedRouteRejectsAnInvalidToken() throws Exception {
        for (MockHttpServletRequestBuilder request : protectedRequests()) {
            mvc.perform(request.header("Authorization", "Bearer token-que-nao-existe"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void aMalformedAuthorizationHeaderIsTreatedAsNoLogin() throws Exception {
        mvc.perform(get("/api/v1/customers").header("Authorization", "Basic YWRtaW46YWRtaW4="))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/customers").header("Authorization", "Bearer"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void theTokenOpensProtectedRoutes() throws Exception {
        getAs("/api/v1/customers").andExpect(status().isOk());
        getAs("/api/v1/auth/me").andExpect(status().isOk()).andExpect(jsonPath("$.email").value(ADMIN_EMAIL));
    }

    @Test
    void loginAndSetupArePublicButOnlyForPost() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(Json.of("email", ADMIN_EMAIL, "password", "errada-123456")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email ou senha inválidos."));
        mvc.perform(get("/api/v1/auth/login")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/auth/setup")).andExpect(status().isUnauthorized());
    }

    @Test
    void setupClosesAfterTheFirstUser() throws Exception {
        // O administrador do teste já foi criado pelo @BeforeEach, então o cadastro inicial está fechado.
        mvc.perform(post("/api/v1/auth/setup").contentType(MediaType.APPLICATION_JSON)
                .content(Json.of("name", "Intruso", "email", "intruso@x.test", "password", "SenhaForte123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Acesso negado"));
    }

    @Test
    void theSiteFormIsTheOnlyPublicWrite() throws Exception {
        mvc.perform(post("/api/v1/public/leads").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()); // chegou no controller (não foi barrado com 401)
        mvc.perform(get("/api/v1/public/leads")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/v1/public/leads")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/public/leads").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aLoggedOutTokenStopsWorkingRightAway() throws Exception {
        mvc.perform(post("/api/v1/auth/logout").header("Authorization", "Bearer " + token)).andExpect(status().isNoContent());
        getAs("/api/v1/customers").andExpect(status().isUnauthorized());
    }
}
