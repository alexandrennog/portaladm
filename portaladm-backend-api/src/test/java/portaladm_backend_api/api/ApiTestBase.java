package portaladm_backend_api.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import portaladm_backend_api.dateBase.Repository.BackupRepository;
import portaladm_backend_api.dateBase.Repository.CustomerRepository;
import portaladm_backend_api.dateBase.Repository.LeadRepository;
import portaladm_backend_api.dateBase.Repository.LicenseRepository;
import portaladm_backend_api.dateBase.Repository.TerminalRepository;
import portaladm_backend_api.dateBase.Repository.UserRepository;
import portaladm_backend_api.dateBase.Repository.UserSessionRepository;
import portaladm_backend_api.support.Json;

/**
 * Base dos testes de integração: sobe a aplicação inteira (Spring Security de verdade, serviços, JPA num H2 em
 * memória) e fala com ela por HTTP simulado (MockMvc). A cada teste o banco é limpo e um administrador novo entra
 * (o cadastro inicial só abre com a tabela de usuários vazia), então {@link #token} já vale no começo do teste.
 */
@SpringBootTest
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@Import(FixedClockConfig.class)
public abstract class ApiTestBase {

    /** "Hoje" dos testes (veja FixedClockConfig). */
    protected static final LocalDate TODAY = LocalDate.of(2027, 1, 2);

    protected static final String ADMIN_EMAIL = "admin@nascom.test";
    protected static final String ADMIN_PASSWORD = "SenhaForte123";

    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected CustomerRepository customers;
    @Autowired
    protected LicenseRepository licenses;
    @Autowired
    protected TerminalRepository terminals;
    @Autowired
    protected BackupRepository backups;
    @Autowired
    protected LeadRepository leads;
    @Autowired
    protected UserRepository users;
    @Autowired
    protected UserSessionRepository sessions;

    /** Token do administrador deste teste. */
    protected String token;

    @BeforeEach
    void resetDatabaseAndLogin() throws Exception {
        backups.deleteAll();
        terminals.deleteAll();
        licenses.deleteAll();
        customers.deleteAll();
        leads.deleteAll();
        sessions.deleteAll();
        users.deleteAll();

        mvc.perform(post("/api/v1/auth/setup").contentType(MediaType.APPLICATION_JSON)
                .content(Json.of("name", "Administrador", "email", ADMIN_EMAIL, "password", ADMIN_PASSWORD)))
                .andExpect(status().isCreated());
        MvcResult login = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(Json.of("email", ADMIN_EMAIL, "password", ADMIN_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
        token = read(login, "$.token");
    }

    // ---- pedidos com o token do administrador ----

    protected ResultActions getAs(String url) throws Exception {
        return mvc.perform(authorized(get(url)));
    }

    protected ResultActions postAs(String url, String json) throws Exception {
        return mvc.perform(authorized(post(url)).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected ResultActions putAs(String url, String json) throws Exception {
        return mvc.perform(authorized(put(url)).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected ResultActions patchAs(String url, String json) throws Exception {
        return mvc.perform(authorized(patch(url)).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected ResultActions deleteAs(String url) throws Exception {
        return mvc.perform(authorized(delete(url)));
    }

    private MockHttpServletRequestBuilder authorized(MockHttpServletRequestBuilder request) {
        return request.header("Authorization", "Bearer " + token);
    }

    // ---- leitura de respostas ----

    protected static <T> T read(ResultActions result, String path) throws Exception {
        return read(result.andReturn(), path);
    }

    protected static <T> T read(MvcResult result, String path) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), path);
    }

    // ---- dados de apoio, criados pela própria API ----

    protected String createCustomer(String name) throws Exception {
        return read(postAs("/api/v1/customers", Json.of("name", name, "city", "Fortaleza", "contact", "Maria",
                "email", "contato@exemplo.test")).andExpect(status().isCreated()), "$.id");
    }

    protected String createLicense(String customerId, LocalDate expiresAt) throws Exception {
        return read(postAs("/api/v1/licenses", Json.of("customerId", customerId, "plan", "Profissional",
                "terminalLimit", 3, "expiresAt", expiresAt.toString())).andExpect(status().isCreated()), "$.id");
    }

    protected String createTerminal(String customerId, String store, String name) throws Exception {
        return read(postAs("/api/v1/terminals", Json.of("customerId", customerId, "store", store, "name", name,
                "version", "1.8.2")).andExpect(status().isCreated()), "$.id");
    }

    protected String createBackup(String customerId, String at) throws Exception {
        return read(postAs("/api/v1/backups", Json.of("customerId", customerId, "at", at, "kind", "Automático",
                "sizeMb", 11.2, "status", "success")).andExpect(status().isCreated()), "$.id");
    }
}
