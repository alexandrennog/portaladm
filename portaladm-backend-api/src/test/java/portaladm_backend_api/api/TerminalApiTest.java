package portaladm_backend_api.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.dateBase.Model.Terminal;
import portaladm_backend_api.support.Json;
import portaladm_backend_api.support.Reflect;

class TerminalApiTest extends ApiTestBase {

    private String customerId;

    @BeforeEach
    void customer() throws Exception {
        customerId = createCustomer("Calçados Aurora");
    }

    private String body(String store, String name, String version) {
        return Json.of("customerId", customerId, "store", store, "name", name, "version", version);
    }

    /** O sistema do caixa ainda não reporta comunicação pela API; o teste grava a última comunicação direto no banco. */
    private void seenAt(String id, java.time.Instant when) {
        Terminal terminal = terminals.findById(UUID.fromString(id)).orElseThrow();
        Reflect.set(terminal, "lastSeen", when);
        terminals.saveAndFlush(terminal);
    }

    @Test
    void registersATerminalThatHasNeverCommunicated() throws Exception {
        postAs("/api/v1/terminals", body("Loja Centro", "CAIXA 01", "1.8.2"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.customerName").value("Calçados Aurora"))
                .andExpect(jsonPath("$.store").value("Loja Centro"))
                .andExpect(jsonPath("$.name").value("CAIXA 01"))
                .andExpect(jsonPath("$.version").value("1.8.2"))
                .andExpect(jsonPath("$.lastSeen").value((Object) null))
                .andExpect(jsonPath("$.online").value(false));
    }

    @Test
    void trimsText() throws Exception {
        postAs("/api/v1/terminals", body("  Loja Centro ", " CAIXA 01  ", " 1.8.2 "))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.store").value("Loja Centro"))
                .andExpect(jsonPath("$.name").value("CAIXA 01"))
                .andExpect(jsonPath("$.version").value("1.8.2"));
    }

    @Test
    void rejectsInvalidData() throws Exception {
        postAs("/api/v1/terminals", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerId").value("Selecione o cliente."))
                .andExpect(jsonPath("$.errors.store").value("Informe a loja."))
                .andExpect(jsonPath("$.errors.name").value("Informe o nome do terminal."))
                .andExpect(jsonPath("$.errors.version").value("Informe a versão instalada."));
        postAs("/api/v1/terminals", body("Loja", "CAIXA 01", "versão nova!"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.version").value("Use a versão no formato 1.8.2 (até 30 letras, números, ponto ou traço)."));
        postAs("/api/v1/terminals", Json.of("customerId", "00000000-0000-0000-0000-000000000000", "store", "L", "name", "C", "version", "1.0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerId").value("O cliente informado não existe."));
    }

    @Test
    void refusesTheSameNameInTheSameStoreButAllowsItElsewhere() throws Exception {
        String other = createCustomer("Outro cliente");
        createTerminal(customerId, "Loja Centro", "CAIXA 01");

        postAs("/api/v1/terminals", body("Loja Centro", "CAIXA 01", "1.0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Já existe um terminal com esse nome nessa loja."));
        postAs("/api/v1/terminals", body("Loja Shopping", "CAIXA 01", "1.0")).andExpect(status().isCreated());
        postAs("/api/v1/terminals", body("Loja Centro", "CAIXA 02", "1.0")).andExpect(status().isCreated());
        postAs("/api/v1/terminals", Json.of("customerId", other, "store", "Loja Centro", "name", "CAIXA 01", "version", "1.0"))
                .andExpect(status().isCreated());
    }

    @Test
    void updatesAndKeepsTheCustomer() throws Exception {
        String id = createTerminal(customerId, "Loja Centro", "CAIXA 01");

        putAs("/api/v1/terminals/" + id, Json.of("store", "Loja Shopping", "name", "CAIXA 09", "version", "1.9.0", "customerId", UUID.randomUUID()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.store").value("Loja Shopping"))
                .andExpect(jsonPath("$.name").value("CAIXA 09"))
                .andExpect(jsonPath("$.version").value("1.9.0"))
                .andExpect(jsonPath("$.customerId").value(customerId));
    }

    @Test
    void updateAllowsKeepingItsOwnNameButNotTakingAnotherOne() throws Exception {
        String first = createTerminal(customerId, "Loja Centro", "CAIXA 01");
        createTerminal(customerId, "Loja Centro", "CAIXA 02");

        putAs("/api/v1/terminals/" + first, body("Loja Centro", "CAIXA 01", "2.0.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("2.0.0"));
        putAs("/api/v1/terminals/" + first, Json.of("store", "Loja Centro", "name", "CAIXA 02", "version", "2.0.0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Já existe um terminal com esse nome nessa loja."));
        putAs("/api/v1/terminals/00000000-0000-0000-0000-000000000000", Json.of("store", "L", "name", "C", "version", "1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void onlineMeansItCommunicatedInTheLastFifteenMinutes() throws Exception {
        String recent = createTerminal(customerId, "Loja", "CAIXA 01");
        String edge = createTerminal(customerId, "Loja", "CAIXA 02");
        String old = createTerminal(customerId, "Loja", "CAIXA 03");
        seenAt(recent, FixedClockConfig.NOW.minus(Duration.ofMinutes(14)));
        seenAt(edge, FixedClockConfig.NOW.minus(Duration.ofMinutes(15)));
        seenAt(old, FixedClockConfig.NOW.minus(Duration.ofDays(2)));

        getAs("/api/v1/terminals/" + recent).andExpect(jsonPath("$.online").value(true));
        getAs("/api/v1/terminals/" + edge).andExpect(jsonPath("$.online").value(false));
        getAs("/api/v1/terminals/" + old).andExpect(jsonPath("$.online").value(false));
    }

    @Test
    void lastSeenComesInTheApiTimeZone() throws Exception {
        String id = createTerminal(customerId, "Loja", "CAIXA 01");
        seenAt(id, java.time.Instant.parse("2027-01-02T14:50:00Z")); // 11:50 em Fortaleza (UTC-3)

        getAs("/api/v1/terminals/" + id).andExpect(jsonPath("$.lastSeen").value("2027-01-02T11:50:00"));
    }

    @Test
    void listsByCustomerStoreAndNameAndFilters() throws Exception {
        String zeta = createCustomer("Zeta Calçados");
        createTerminal(zeta, "Matriz", "CAIXA 01");
        createTerminal(customerId, "Loja Shopping", "CAIXA 01");
        createTerminal(customerId, "Loja Centro", "CAIXA 02");
        createTerminal(customerId, "Loja Centro", "CAIXA 01");

        getAs("/api/v1/terminals")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].customerName").value("Calçados Aurora"))
                .andExpect(jsonPath("$[0].store").value("Loja Centro"))
                .andExpect(jsonPath("$[0].name").value("CAIXA 01"))
                .andExpect(jsonPath("$[1].name").value("CAIXA 02"))
                .andExpect(jsonPath("$[2].store").value("Loja Shopping"))
                .andExpect(jsonPath("$[3].customerName").value("Zeta Calçados"));
        getAs("/api/v1/terminals?customerId=" + zeta).andExpect(jsonPath("$.length()").value(1));
        getAs("/api/v1/terminals?limit=2").andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getsAndDeletes() throws Exception {
        String id = createTerminal(customerId, "Loja", "CAIXA 01");

        getAs("/api/v1/terminals/" + id).andExpect(status().isOk());
        getAs("/api/v1/terminals/00000000-0000-0000-0000-000000000000").andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Terminal não encontrado: 00000000-0000-0000-0000-000000000000."));
        deleteAs("/api/v1/terminals/" + id).andExpect(status().isNoContent());
        getAs("/api/v1/terminals/" + id).andExpect(status().isNotFound());
        deleteAs("/api/v1/terminals/" + id).andExpect(status().isNotFound());
    }
}
