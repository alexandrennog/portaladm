package portaladm_backend_api.api;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.support.Json;
import portaladm_backend_api.utils.LicenseKeyGenerator;

class LicenseApiTest extends ApiTestBase {

    private String customerId;

    @BeforeEach
    void customer() throws Exception {
        customerId = createCustomer("Calçados Aurora");
    }

    private String body(String plan, Object limit, LocalDate expiresAt) {
        return Json.of("customerId", customerId, "plan", plan, "terminalLimit", limit, "expiresAt", expiresAt.toString());
    }

    @Test
    void issuesALicenseWithAGeneratedKey() throws Exception {
        String key = read(postAs("/api/v1/licenses", body("Profissional", 3, TODAY.plusMonths(12)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.customerName").value("Calçados Aurora"))
                .andExpect(jsonPath("$.plan").value("Profissional"))
                .andExpect(jsonPath("$.terminalLimit").value(3))
                .andExpect(jsonPath("$.expiresAt").value(TODAY.plusMonths(12).toString()))
                .andExpect(jsonPath("$.status").value("active"))
                .andExpect(jsonPath("$.blocked").value(false)), "$.key");

        assertTrue(key.matches(LicenseKeyGenerator.FORMAT), "chave fora do formato: " + key);
    }

    @Test
    void everyLicenseGetsADifferentKey() throws Exception {
        String first = read(postAs("/api/v1/licenses", body("Básico", 1, TODAY.plusYears(1))), "$.key");
        String second = read(postAs("/api/v1/licenses", body("Básico", 1, TODAY.plusYears(1))), "$.key");

        assertNotEquals(first, second);
    }

    @Test
    void acceptsAllThreePlansWithTheirPortugueseNames() throws Exception {
        for (String plan : new String[] { "Básico", "Profissional", "Rede" }) {
            postAs("/api/v1/licenses", body(plan, 2, TODAY.plusYears(1)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.plan").value(plan));
        }
    }

    @Test
    void rejectsInvalidData() throws Exception {
        postAs("/api/v1/licenses", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerId").value("Selecione o cliente."))
                .andExpect(jsonPath("$.errors.plan").value("Selecione o plano."))
                .andExpect(jsonPath("$.errors.terminalLimit").value("Informe o limite de terminais."))
                .andExpect(jsonPath("$.errors.expiresAt").value("Informe a validade."));
        postAs("/api/v1/licenses", body("Profissional", 0, TODAY.plusYears(1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.terminalLimit").value("O limite de terminais deve ser de pelo menos 1."));
        postAs("/api/v1/licenses", body("Profissional", 1001, TODAY.plusYears(1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.terminalLimit").value("O limite de terminais pode ser de no máximo 1000."));
    }

    @Test
    void rejectsAnUnknownPlanNamingTheField() throws Exception {
        postAs("/api/v1/licenses", body("Ouro", 3, TODAY.plusYears(1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.plan").value("Valor inválido para 'plan'."));
    }

    @Test
    void rejectsAnUnknownCustomerNamingTheField() throws Exception {
        postAs("/api/v1/licenses", Json.of("customerId", "00000000-0000-0000-0000-000000000000", "plan", "Básico",
                "terminalLimit", 1, "expiresAt", TODAY.plusYears(1).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors.customerId").value("O cliente informado não existe."));
    }

    @Test
    void statusIsWorkedOutFromTheExpiryDate() throws Exception {
        String inThirtyOne = createLicense(customerId, TODAY.plusDays(31));
        String inThirty = createLicense(customerId, TODAY.plusDays(30));
        String today = createLicense(customerId, TODAY);
        String yesterday = createLicense(customerId, TODAY.minusDays(1));

        getAs("/api/v1/licenses/" + inThirtyOne).andExpect(jsonPath("$.status").value("active"));
        getAs("/api/v1/licenses/" + inThirty).andExpect(jsonPath("$.status").value("expiring"));
        getAs("/api/v1/licenses/" + today).andExpect(jsonPath("$.status").value("expiring"));
        getAs("/api/v1/licenses/" + yesterday).andExpect(jsonPath("$.status").value("expired"));
    }

    @Test
    void blocksAndUnblocksWithoutTouchingTheExpiry() throws Exception {
        String id = createLicense(customerId, TODAY.plusYears(1));

        patchAs("/api/v1/licenses/" + id, Json.of("blocked", true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("blocked"))
                .andExpect(jsonPath("$.blocked").value(true))
                .andExpect(jsonPath("$.expiresAt").value(TODAY.plusYears(1).toString()));
        patchAs("/api/v1/licenses/" + id, Json.of("blocked", false))
                .andExpect(jsonPath("$.status").value("active"))
                .andExpect(jsonPath("$.blocked").value(false));
    }

    @Test
    void blockedWinsOverExpired() throws Exception {
        String id = createLicense(customerId, TODAY.minusDays(10));

        patchAs("/api/v1/licenses/" + id, Json.of("blocked", true)).andExpect(jsonPath("$.status").value("blocked"));
        patchAs("/api/v1/licenses/" + id, Json.of("blocked", false)).andExpect(jsonPath("$.status").value("expired"));
    }

    @Test
    void blockRequiresTheFlag() throws Exception {
        String id = createLicense(customerId, TODAY.plusYears(1));

        patchAs("/api/v1/licenses/" + id, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.blocked").value("Informe se a licença fica bloqueada."));
        patchAs("/api/v1/licenses/00000000-0000-0000-0000-000000000000", Json.of("blocked", true)).andExpect(status().isNotFound());
    }

    @Test
    void updatesPlanLimitAndExpiryButNeverTheKeyOrTheCustomer() throws Exception {
        String other = createCustomer("Outro cliente");
        String id = createLicense(customerId, TODAY.plusMonths(1));
        String key = read(getAs("/api/v1/licenses/" + id), "$.key");

        putAs("/api/v1/licenses/" + id, Json.of("plan", "Rede", "terminalLimit", 8, "expiresAt", TODAY.plusYears(2).toString(),
                "customerId", other, "key", "NSC-0000-0000-0000-0000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plan").value("Rede"))
                .andExpect(jsonPath("$.terminalLimit").value(8))
                .andExpect(jsonPath("$.expiresAt").value(TODAY.plusYears(2).toString()))
                .andExpect(jsonPath("$.status").value("active"))
                .andExpect(jsonPath("$.key").value(key))
                .andExpect(jsonPath("$.customerId").value(customerId));
    }

    @Test
    void updateKeepsTheBlock() throws Exception {
        String id = createLicense(customerId, TODAY.plusMonths(1));
        patchAs("/api/v1/licenses/" + id, Json.of("blocked", true));

        putAs("/api/v1/licenses/" + id, Json.of("plan", "Básico", "terminalLimit", 1, "expiresAt", TODAY.plusYears(1).toString()))
                .andExpect(jsonPath("$.status").value("blocked"));
    }

    @Test
    void updateValidatesAndReports404() throws Exception {
        String id = createLicense(customerId, TODAY.plusMonths(1));

        putAs("/api/v1/licenses/" + id, "{}").andExpect(status().isBadRequest());
        putAs("/api/v1/licenses/00000000-0000-0000-0000-000000000000",
                Json.of("plan", "Básico", "terminalLimit", 1, "expiresAt", TODAY.toString())).andExpect(status().isNotFound());
    }

    @Test
    void renewAddsMonthsToTheCurrentExpiry() throws Exception {
        String id = createLicense(customerId, LocalDate.of(2027, 8, 14));

        postAs("/api/v1/licenses/" + id + "/renew", Json.of("months", 12))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresAt").value("2028-08-14"))
                .andExpect(jsonPath("$.status").value("active"));
    }

    @Test
    void renewOfAnExpiredLicenseCountsFromToday() throws Exception {
        String id = createLicense(customerId, TODAY.minusMonths(5));

        postAs("/api/v1/licenses/" + id + "/renew", Json.of("months", 6))
                .andExpect(jsonPath("$.expiresAt").value(TODAY.plusMonths(6).toString()))
                .andExpect(jsonPath("$.status").value("active"));
    }

    @Test
    void renewDoesNotUnblock() throws Exception {
        String id = createLicense(customerId, TODAY.plusMonths(1));
        patchAs("/api/v1/licenses/" + id, Json.of("blocked", true));

        postAs("/api/v1/licenses/" + id + "/renew", Json.of("months", 1)).andExpect(jsonPath("$.status").value("blocked"));
    }

    @Test
    void renewValidatesTheNumberOfMonths() throws Exception {
        String id = createLicense(customerId, TODAY.plusMonths(1));

        postAs("/api/v1/licenses/" + id + "/renew", "{}").andExpect(status().isBadRequest());
        postAs("/api/v1/licenses/" + id + "/renew", Json.of("months", 0))
                .andExpect(jsonPath("$.errors.months").value("Renove por pelo menos 1 mês."));
        postAs("/api/v1/licenses/" + id + "/renew", Json.of("months", 61))
                .andExpect(jsonPath("$.errors.months").value("Renove por no máximo 60 meses."));
        postAs("/api/v1/licenses/00000000-0000-0000-0000-000000000000/renew", Json.of("months", 1)).andExpect(status().isNotFound());
    }

    @Test
    void listsTheOnesThatExpireFirstFirstAndFiltersByCustomer() throws Exception {
        String other = createCustomer("Outro cliente");
        createLicense(customerId, TODAY.plusMonths(8));
        createLicense(customerId, TODAY.plusDays(3));
        createLicense(other, TODAY.plusMonths(1));

        getAs("/api/v1/licenses")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].expiresAt").value(TODAY.plusDays(3).toString()))
                .andExpect(jsonPath("$[1].expiresAt").value(TODAY.plusMonths(1).toString()))
                .andExpect(jsonPath("$[2].expiresAt").value(TODAY.plusMonths(8).toString()));
        getAs("/api/v1/licenses?customerId=" + customerId).andExpect(jsonPath("$.length()").value(2));
        getAs("/api/v1/licenses?customerId=" + other).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].customerName").value("Outro cliente"));
        getAs("/api/v1/licenses?limit=1").andExpect(jsonPath("$.length()").value(1));
        getAs("/api/v1/licenses?customerId=nao-e-uuid").andExpect(status().isBadRequest());
    }

    @Test
    void getsAndDeletes() throws Exception {
        String id = createLicense(customerId, TODAY.plusMonths(1));

        getAs("/api/v1/licenses/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        getAs("/api/v1/licenses/00000000-0000-0000-0000-000000000000").andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Licença não encontrada: 00000000-0000-0000-0000-000000000000."));
        deleteAs("/api/v1/licenses/" + id).andExpect(status().isNoContent());
        getAs("/api/v1/licenses/" + id).andExpect(status().isNotFound());
        deleteAs("/api/v1/licenses/" + id).andExpect(status().isNotFound());
    }
}
