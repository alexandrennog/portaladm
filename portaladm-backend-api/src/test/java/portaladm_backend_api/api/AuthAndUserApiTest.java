package portaladm_backend_api.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import portaladm_backend_api.support.Json;

/** Login, sessão e usuários por HTTP, com a cadeia do Spring Security de verdade. */
class AuthAndUserApiTest extends ApiTestBase {

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(Json.of("email", email, "password", password)));
    }

    private String createUser(String name, String email, String password) throws Exception {
        return read(postAs("/api/v1/user", Json.of("name", name, "email", email, "password", password)).andExpect(status().isCreated()), "$.id");
    }

    @Test
    void loginReturnsATokenThatIdentifiesTheUser() throws Exception {
        String other = read(login(ADMIN_EMAIL, ADMIN_PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresAt").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist()), "$.token");

        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + other))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Administrador"));
    }

    @Test
    void wrongPasswordAndUnknownEmailLookTheSame() throws Exception {
        login(ADMIN_EMAIL, "senha-errada-123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email ou senha inválidos."));
        login("ninguem@nascom.test", "senha-errada-123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email ou senha inválidos."));
    }

    @Test
    void emailLoginIgnoresCaseAndSpaces() throws Exception {
        login("  ADMIN@Nascom.TEST ", ADMIN_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void lockoutAfterFiveWrongPasswords() throws Exception {
        String email = "bloqueio@nascom.test";
        createUser("Bloqueio", email, "SenhaForte123");

        for (int i = 0; i < 5; i++) {
            login(email, "errada-" + i + "-xxxx").andExpect(status().isUnauthorized());
        }
        login(email, "SenhaForte123").andExpect(status().isTooManyRequests());
    }

    @Test
    void logoutEndsOnlyThatSession() throws Exception {
        String second = read(login(ADMIN_EMAIL, ADMIN_PASSWORD), "$.token");

        mvc.perform(post("/api/v1/auth/logout").header("Authorization", "Bearer " + second)).andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + second)).andExpect(status().isUnauthorized());
        getAs("/api/v1/auth/me").andExpect(status().isOk());
    }

    @Test
    void changingThePasswordKeepsThisSessionAndEndsTheOthers() throws Exception {
        String other = read(login(ADMIN_EMAIL, ADMIN_PASSWORD), "$.token");

        putAs("/api/v1/auth/password", Json.of("currentPassword", ADMIN_PASSWORD, "newPassword", "NovaSenha456")).andExpect(status().isNoContent());

        getAs("/api/v1/auth/me").andExpect(status().isOk());
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + other)).andExpect(status().isUnauthorized());
        login(ADMIN_EMAIL, ADMIN_PASSWORD).andExpect(status().isUnauthorized());
        login(ADMIN_EMAIL, "NovaSenha456").andExpect(status().isOk());
    }

    @Test
    void changingThePasswordChecksTheCurrentOneAndTheRules() throws Exception {
        putAs("/api/v1/auth/password", Json.of("currentPassword", "errada-123456", "newPassword", "NovaSenha456")).andExpect(status().isBadRequest());
        putAs("/api/v1/auth/password", Json.of("currentPassword", ADMIN_PASSWORD, "newPassword", ADMIN_PASSWORD)).andExpect(status().isBadRequest());
        putAs("/api/v1/auth/password", Json.of("currentPassword", ADMIN_PASSWORD, "newPassword", "curta"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.newPassword").value("A nova senha deve ter de 8 a 72 caracteres."));
    }

    @Test
    void createsListsUpdatesAndDeletesUsers() throws Exception {
        String id = createUser("Ana Souza", "ana@nascom.test", "SenhaForte123");

        getAs("/api/v1/user")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(2));
        getAs("/api/v1/user?search=souza").andExpect(jsonPath("$.totalElements").value(1)).andExpect(jsonPath("$.content[0].email").value("ana@nascom.test"));
        getAs("/api/v1/user/" + id).andExpect(jsonPath("$.name").value("Ana Souza"));
        putAs("/api/v1/user/" + id, Json.of("name", "Ana Lima", "email", "ana.lima@nascom.test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana Lima"));
        login("ana.lima@nascom.test", "SenhaForte123").andExpect(status().isOk());

        deleteAs("/api/v1/user/" + id).andExpect(status().isNoContent());
        login("ana.lima@nascom.test", "SenhaForte123").andExpect(status().isUnauthorized());
    }

    @Test
    void refusesADuplicateEmailAndAnInvalidUser() throws Exception {
        createUser("Ana", "ana@nascom.test", "SenhaForte123");

        postAs("/api/v1/user", Json.of("name", "Outra Ana", "email", "ANA@nascom.test", "password", "SenhaForte123"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Email já cadastrado"));
        postAs("/api/v1/user", Json.of("name", "", "email", "x", "password", "123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Informe o nome."))
                .andExpect(jsonPath("$.errors.email").value("Informe um email válido."))
                .andExpect(jsonPath("$.errors.password").value("A senha deve ter de 8 a 72 caracteres."));
    }

    @Test
    void cannotDeleteYourOwnUser() throws Exception {
        String myId = read(getAs("/api/v1/auth/me"), "$.id");

        deleteAs("/api/v1/user/" + myId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Você não pode apagar o seu próprio usuário."));
        getAs("/api/v1/auth/me").andExpect(status().isOk());
    }

    @Test
    void deletingAUserEndsItsSessionsRightAway() throws Exception {
        String id = createUser("Ana", "ana@nascom.test", "SenhaForte123");
        String anaToken = read(login("ana@nascom.test", "SenhaForte123"), "$.token");
        mvc.perform(get("/api/v1/customers").header("Authorization", "Bearer " + anaToken)).andExpect(status().isOk());

        deleteAs("/api/v1/user/" + id).andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/customers").header("Authorization", "Bearer " + anaToken)).andExpect(status().isUnauthorized());
    }
}
