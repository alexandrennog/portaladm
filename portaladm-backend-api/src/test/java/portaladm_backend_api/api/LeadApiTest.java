package portaladm_backend_api.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import portaladm_backend_api.support.Json;

class LeadApiTest extends ApiTestBase {

    @Autowired
    private JdbcTemplate jdbc;

    private String body(String name, String email) {
        return Json.of("name", name, "email", email, "company", "Passarela Calçados", "segment", "Calçados",
                "phone", "(85) 99871-2043", "stores", "2 a 5 lojas");
    }

    private String createLead(String name, String email) throws Exception {
        return read(postAs("/api/v1/leads", body(name, email)).andExpect(status().isCreated()), "$.id");
    }

    @Test
    void registersALeadAsNewByDefault() throws Exception {
        postAs("/api/v1/leads", body("Patrícia Moura", "PATRICIA@passarela.test"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Patrícia Moura"))
                .andExpect(jsonPath("$.email").value("patricia@passarela.test"))
                .andExpect(jsonPath("$.company").value("Passarela Calçados"))
                .andExpect(jsonPath("$.segment").value("Calçados"))
                .andExpect(jsonPath("$.phone").value("(85) 99871-2043"))
                .andExpect(jsonPath("$.stores").value("2 a 5 lojas"))
                .andExpect(jsonPath("$.status").value("new"))
                .andExpect(jsonPath("$.createdAt").value("2027-01-02T12:00:00"));
    }

    @Test
    void acceptsAStatusWhenRegisteredByHand() throws Exception {
        postAs("/api/v1/leads", Json.of("name", "Ana", "email", "a@x.test", "company", "Loja", "segment", "Calçados",
                "phone", "85998712043", "stores", "1 loja", "status", "contacted"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("contacted"));
    }

    @Test
    void rejectsInvalidData() throws Exception {
        postAs("/api/v1/leads", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Informe o nome."))
                .andExpect(jsonPath("$.errors.email").value("Informe o email."))
                .andExpect(jsonPath("$.errors.company").value("Informe a empresa."))
                .andExpect(jsonPath("$.errors.segment").value("Informe o segmento."))
                .andExpect(jsonPath("$.errors.phone").value("Informe o telefone."))
                .andExpect(jsonPath("$.errors.stores").value("Informe a quantidade de lojas."));
        postAs("/api/v1/leads", Json.of("name", "Ana", "email", "a@x.test", "company", "Loja", "segment", "Calçados",
                "phone", "123", "stores", "1 loja"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phone").value("Informe o telefone com DDD."));
        postAs("/api/v1/leads", Json.of("name", "Ana", "email", "a@x.test", "company", "Loja", "segment", "Calçados",
                "phone", "(85) 99871-2043", "stores", "1 loja", "status", "talvez"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").value("Valor inválido para 'status'."));
    }

    @Test
    void changesTheFunnelStageWithPatch() throws Exception {
        String id = createLead("Ana", "ana@x.test");

        for (String stage : new String[] { "contacted", "demo", "won", "lost", "new" }) {
            patchAs("/api/v1/leads/" + id, Json.of("status", stage))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(stage));
        }
        getAs("/api/v1/leads/" + id).andExpect(jsonPath("$.status").value("new"));
    }

    @Test
    void patchRejectsAnUnknownOrMissingStage() throws Exception {
        String id = createLead("Ana", "ana@x.test");

        patchAs("/api/v1/leads/" + id, Json.of("status", "arquivado"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").value("Valor inválido para 'status'."));
        patchAs("/api/v1/leads/" + id, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").value("Informe a situação."));
        patchAs("/api/v1/leads/00000000-0000-0000-0000-000000000000", Json.of("status", "won")).andExpect(status().isNotFound());
        getAs("/api/v1/leads/" + id).andExpect(jsonPath("$.status").value("new"));
    }

    @Test
    void updatesDataAndKeepsTheStageWhenOmitted() throws Exception {
        String id = createLead("Ana", "ana@x.test");
        patchAs("/api/v1/leads/" + id, Json.of("status", "demo"));

        putAs("/api/v1/leads/" + id, Json.of("name", "Ana Souza", "email", "ANA.SOUZA@x.test", "company", "Souza Calçados",
                "segment", "Outro varejo", "phone", "(88) 3255-4410", "stores", "6 ou mais lojas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana Souza"))
                .andExpect(jsonPath("$.email").value("ana.souza@x.test"))
                .andExpect(jsonPath("$.company").value("Souza Calçados"))
                .andExpect(jsonPath("$.segment").value("Outro varejo"))
                .andExpect(jsonPath("$.phone").value("(88) 3255-4410"))
                .andExpect(jsonPath("$.stores").value("6 ou mais lojas"))
                .andExpect(jsonPath("$.status").value("demo"))
                .andExpect(jsonPath("$.createdAt").value("2027-01-02T12:00:00"));
        putAs("/api/v1/leads/" + id, Json.of("name", "Ana Souza", "email", "a@x.test", "company", "S", "segment", "C",
                "phone", "(88) 3255-4410", "stores", "1 loja", "status", "won"))
                .andExpect(jsonPath("$.status").value("won"));
    }

    @Test
    void updateValidatesAndReports404() throws Exception {
        String id = createLead("Ana", "ana@x.test");

        putAs("/api/v1/leads/" + id, "{}").andExpect(status().isBadRequest());
        putAs("/api/v1/leads/00000000-0000-0000-0000-000000000000", body("Ana", "ana@x.test")).andExpect(status().isNotFound());
    }

    @Test
    void listsTheNewestFirstAndFiltersByStage() throws Exception {
        String older = createLead("Mais antigo", "a@x.test");
        String newer = createLead("Mais novo", "b@x.test");
        String middle = createLead("Do meio", "c@x.test");
        // A API carimba todos com "agora"; para testar a ordem, o teste recua o horário direto no banco.
        backdate(older, Instant.parse("2026-12-10T12:00:00Z"));
        backdate(middle, Instant.parse("2026-12-15T12:00:00Z"));
        patchAs("/api/v1/leads/" + middle, Json.of("status", "contacted"));

        getAs("/api/v1/leads")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(newer))
                .andExpect(jsonPath("$[1].id").value(middle))
                .andExpect(jsonPath("$[2].id").value(older));
        getAs("/api/v1/leads?status=contacted").andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(middle));
        getAs("/api/v1/leads?status=new").andExpect(jsonPath("$.length()").value(2));
        getAs("/api/v1/leads?status=won").andExpect(jsonPath("$.length()").value(0));
        getAs("/api/v1/leads?status=").andExpect(jsonPath("$.length()").value(3));
        getAs("/api/v1/leads?limit=1").andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(newer));
    }

    @Test
    void anUnknownStatusFilterIsRefusedInsteadOfReturningNothing() throws Exception {
        getAs("/api/v1/leads?status=arquivado")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").value("Situação inválida. Use new, contacted, demo, won ou lost."));
    }

    @Test
    void getsAndDeletes() throws Exception {
        String id = createLead("Ana", "ana@x.test");

        getAs("/api/v1/leads/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Ana"));
        getAs("/api/v1/leads/00000000-0000-0000-0000-000000000000").andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Lead não encontrado: 00000000-0000-0000-0000-000000000000."));
        deleteAs("/api/v1/leads/" + id).andExpect(status().isNoContent());
        getAs("/api/v1/leads/" + id).andExpect(status().isNotFound());
        deleteAs("/api/v1/leads/" + id).andExpect(status().isNotFound());
    }

    /** createdAt não é atualizável pelo JPA (de propósito), então o teste recua o horário com SQL direto. */
    private void backdate(String id, Instant when) {
        jdbc.update("update leads set created_at = ? where id = ?", OffsetDateTime.ofInstant(when, ZoneOffset.UTC), UUID.fromString(id));
    }
}
