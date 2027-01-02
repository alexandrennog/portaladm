package portaladm_backend_api.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import portaladm_backend_api.support.Json;

class CustomerApiTest extends ApiTestBase {

    private String body(String name) {
        return Json.of("name", name, "city", "Fortaleza", "contact", "Marina Lopes", "email", "contato@aurora.test");
    }

    @Test
    void createsACustomerAndSinceDefaultsToToday() throws Exception {
        postAs("/api/v1/customers", body("Calçados Aurora"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Calçados Aurora"))
                .andExpect(jsonPath("$.city").value("Fortaleza"))
                .andExpect(jsonPath("$.contact").value("Marina Lopes"))
                .andExpect(jsonPath("$.email").value("contato@aurora.test"))
                .andExpect(jsonPath("$.since").value(TODAY.toString()));
    }

    @Test
    void keepsTheSinceDateWhenInformed() throws Exception {
        postAs("/api/v1/customers", Json.of("name", "Passo Certo", "city", "Maracanaú", "contact", "Helena",
                "email", "h@passo.test", "since", "2023-11-20"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.since").value("2023-11-20"));
    }

    @Test
    void trimsTextAndLowercasesTheEmail() throws Exception {
        postAs("/api/v1/customers", Json.of("name", "  Loja Sol  ", "city", " Sobral ", "contact", " Túlio ", "email", "  TULIO@Loja.TEST "))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Loja Sol"))
                .andExpect(jsonPath("$.city").value("Sobral"))
                .andExpect(jsonPath("$.email").value("tulio@loja.test"));
    }

    @Test
    void rejectsInvalidDataListingEveryFieldWithAMessage() throws Exception {
        postAs("/api/v1/customers", Json.of("name", "", "city", "", "contact", "", "email", "isso-nao-e-email"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors.name").value("Informe o nome da empresa."))
                .andExpect(jsonPath("$.errors.city").value("Informe a cidade."))
                .andExpect(jsonPath("$.errors.contact").value("Informe o contato."))
                .andExpect(jsonPath("$.errors.email").value("Informe um email válido."));
        postAs("/api/v1/customers", "{}").andExpect(status().isBadRequest());
        postAs("/api/v1/customers", Json.of("name", "x".repeat(121), "city", "a", "contact", "b", "email", "a@b.test"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("O nome pode ter no máximo 120 caracteres."));
    }

    @Test
    void rejectsAMalformedBodyInPortuguese() throws Exception {
        postAs("/api/v1/customers", "{isso não é json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O corpo do pedido está ausente ou mal formado."));
        postAs("/api/v1/customers", Json.of("name", "A", "city", "B", "contact", "C", "email", "a@b.test", "since", "ontem"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.since").value("Valor inválido para 'since'."));
    }

    @Test
    void listsInAlphabeticalOrderAndHonoursTheLimit() throws Exception {
        createCustomer("Moda Pé");
        createCustomer("Aurora");
        createCustomer("Trilha Urbana");

        getAs("/api/v1/customers")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("Aurora"))
                .andExpect(jsonPath("$[1].name").value("Moda Pé"))
                .andExpect(jsonPath("$[2].name").value("Trilha Urbana"));
        getAs("/api/v1/customers?limit=2").andExpect(jsonPath("$.length()").value(2));
        getAs("/api/v1/customers?limit=0").andExpect(jsonPath("$.length()").value(1)); // ajustado para o mínimo
        getAs("/api/v1/customers?limit=-5").andExpect(jsonPath("$.length()").value(1));
        getAs("/api/v1/customers?limit=abc").andExpect(status().isBadRequest());
    }

    @Test
    void emptyListIsAnEmptyArray() throws Exception {
        getAs("/api/v1/customers").andExpect(status().isOk()).andExpect(jsonPath("$").isArray()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getsOneCustomerAndReports404ForAMissingOne() throws Exception {
        String id = createCustomer("Aurora");

        getAs("/api/v1/customers/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Aurora"));
        getAs("/api/v1/customers/00000000-0000-0000-0000-000000000000")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Não encontrado"))
                .andExpect(jsonPath("$.detail").value("Cliente não encontrado: 00000000-0000-0000-0000-000000000000."));
        getAs("/api/v1/customers/isso-nao-e-uuid")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Valor inválido para 'id'."));
    }

    @Test
    void updatesAndKeepsSinceWhenOmitted() throws Exception {
        String id = read(postAs("/api/v1/customers", Json.of("name", "Aurora", "city", "Fortaleza", "contact", "Marina",
                "email", "a@aurora.test", "since", "2024-03-12")), "$.id");

        putAs("/api/v1/customers/" + id, Json.of("name", "Aurora Calçados", "city", "Caucaia", "contact", "Rogério", "email", "NOVO@aurora.test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aurora Calçados"))
                .andExpect(jsonPath("$.city").value("Caucaia"))
                .andExpect(jsonPath("$.contact").value("Rogério"))
                .andExpect(jsonPath("$.email").value("novo@aurora.test"))
                .andExpect(jsonPath("$.since").value("2024-03-12"));
        putAs("/api/v1/customers/" + id, Json.of("name", "Aurora", "city", "Caucaia", "contact", "R", "email", "a@aurora.test", "since", "2020-01-01"))
                .andExpect(jsonPath("$.since").value("2020-01-01"));
        getAs("/api/v1/customers/" + id).andExpect(jsonPath("$.name").value("Aurora"));
    }

    @Test
    void updateValidatesAndReports404() throws Exception {
        String id = createCustomer("Aurora");

        putAs("/api/v1/customers/" + id, Json.of("name", "", "city", "a", "contact", "b", "email", "a@b.test"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Informe o nome da empresa."));
        putAs("/api/v1/customers/00000000-0000-0000-0000-000000000000", body("X")).andExpect(status().isNotFound());
    }

    @Test
    void deletesACustomer() throws Exception {
        String id = createCustomer("Aurora");

        deleteAs("/api/v1/customers/" + id).andExpect(status().isNoContent());
        getAs("/api/v1/customers/" + id).andExpect(status().isNotFound());
        deleteAs("/api/v1/customers/" + id).andExpect(status().isNotFound());
    }

    @Test
    void refusesToDeleteACustomerWithALicenseOrATerminal() throws Exception {
        String withLicense = createCustomer("Com licença");
        createLicense(withLicense, TODAY.plusYears(1));
        String withTerminal = createCustomer("Com terminal");
        createTerminal(withTerminal, "Matriz", "CAIXA 01");

        deleteAs("/api/v1/customers/" + withLicense)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Este cliente ainda tem licenças ou terminais. Exclua-os antes de excluir o cliente."));
        deleteAs("/api/v1/customers/" + withTerminal).andExpect(status().isConflict());
        getAs("/api/v1/customers/" + withLicense).andExpect(status().isOk());
    }

    @Test
    void deletingACustomerAlsoDeletesItsBackupHistory() throws Exception {
        String id = createCustomer("Só backups");
        String other = createCustomer("Outro");
        createBackup(id, "2026-12-17T17:56");
        createBackup(id, "2026-12-16T17:56");
        createBackup(other, "2026-12-16T10:00");

        deleteAs("/api/v1/customers/" + id).andExpect(status().isNoContent());

        getAs("/api/v1/backups").andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].customerId").value(other));
    }

    @Test
    void oncePlainLicensesAreGoneTheCustomerCanBeDeleted() throws Exception {
        String id = createCustomer("Aurora");
        String license = createLicense(id, LocalDate.of(2027, 8, 14));

        deleteAs("/api/v1/customers/" + id).andExpect(status().isConflict());
        deleteAs("/api/v1/licenses/" + license).andExpect(status().isNoContent());
        deleteAs("/api/v1/customers/" + id).andExpect(status().isNoContent());
    }
}
