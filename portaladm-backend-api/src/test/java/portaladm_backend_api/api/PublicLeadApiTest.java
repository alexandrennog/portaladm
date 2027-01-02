package portaladm_backend_api.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import portaladm_backend_api.support.Json;
import portaladm_backend_api.utils.LeadIntakeLimiter;

/** O formulário "Agendar demonstração" do site: rota pública, sem token. */
class PublicLeadApiTest extends ApiTestBase {

    /** Cada teste usa um email só seu: o limite por email vive na memória e atravessa os testes. */
    private static String uniqueEmail() {
        return "lead-" + UUID.randomUUID() + "@loja.test";
    }

    private String form(String email) {
        return Json.of("name", "Patrícia Moura", "email", email, "company", "Passarela Calçados", "segment", "Calçados",
                "phone", "(85) 99871-2043", "stores", "2 a 5 lojas");
    }

    private ResultActions send(String json) throws Exception {
        return mvc.perform(post("/api/v1/public/leads").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void receivesTheFormWithoutLoginAndOnlyConfirmsReceipt() throws Exception {
        send(form(uniqueEmail()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.received").value(true))
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist());
    }

    @Test
    void theLeadShowsUpInThePanelAsNew() throws Exception {
        String email = "Patricia." + UUID.randomUUID() + "@Passarela.test";
        send(form(email)).andExpect(status().isCreated());

        getAs("/api/v1/leads")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Patrícia Moura"))
                .andExpect(jsonPath("$[0].email").value(email.toLowerCase()))
                .andExpect(jsonPath("$[0].company").value("Passarela Calçados"))
                .andExpect(jsonPath("$[0].segment").value("Calçados"))
                .andExpect(jsonPath("$[0].stores").value("2 a 5 lojas"))
                .andExpect(jsonPath("$[0].status").value("new"))
                .andExpect(jsonPath("$[0].createdAt").value("2027-01-02T12:00:00"));
    }

    @Test
    void aVisitorCannotPickTheFunnelStage() throws Exception {
        String email = uniqueEmail();
        send(Json.of("name", "Ana", "email", email, "company", "Loja", "segment", "Calçados", "phone", "85998712043",
                "stores", "1 loja", "status", "won", "id", UUID.randomUUID().toString(), "createdAt", "2001-01-01T00:00:00"))
                .andExpect(status().isCreated());

        getAs("/api/v1/leads")
                .andExpect(jsonPath("$[0].status").value("new"))
                .andExpect(jsonPath("$[0].createdAt").value("2027-01-02T12:00:00"));
    }

    @Test
    void validatesTheForm() throws Exception {
        send("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Informe o nome."))
                .andExpect(jsonPath("$.errors.email").value("Informe o email."))
                .andExpect(jsonPath("$.errors.company").value("Informe a empresa."))
                .andExpect(jsonPath("$.errors.segment").value("Informe o segmento."))
                .andExpect(jsonPath("$.errors.phone").value("Informe o telefone."))
                .andExpect(jsonPath("$.errors.stores").value("Informe a quantidade de lojas."));
        send(Json.of("name", "Ana", "email", "isso-nao-e-email", "company", "Loja", "segment", "Calçados", "phone", "12", "stores", "1 loja"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("Informe um email válido."))
                .andExpect(jsonPath("$.errors.phone").value("Informe o telefone com DDD."));
        send("isso não é json").andExpect(status().isBadRequest());
        getAs("/api/v1/leads").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void limitsRepeatedRequestsForTheSameEmail() throws Exception {
        String email = uniqueEmail();

        for (int i = 0; i < LeadIntakeLimiter.PER_EMAIL; i++) {
            send(form(email)).andExpect(status().isCreated());
        }
        send(form(email))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.title").value("Muitos pedidos"));
        send(form(uniqueEmail())).andExpect(status().isCreated()); // outro email segue livre
        getAs("/api/v1/leads").andExpect(jsonPath("$.length()").value(LeadIntakeLimiter.PER_EMAIL + 1));
    }

    @Test
    void theLimitIgnoresCaseAndSpacesInTheEmail() throws Exception {
        String email = uniqueEmail();

        for (int i = 0; i < LeadIntakeLimiter.PER_EMAIL; i++) {
            send(form(email)).andExpect(status().isCreated());
        }
        send(form("  " + email.toUpperCase() + " ")).andExpect(status().isTooManyRequests());
    }
}
