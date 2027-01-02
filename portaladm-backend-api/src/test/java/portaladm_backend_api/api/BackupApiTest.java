package portaladm_backend_api.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.support.Json;

class BackupApiTest extends ApiTestBase {

    private String customerId;

    @BeforeEach
    void customer() throws Exception {
        customerId = createCustomer("Calçados Aurora");
    }

    private String body(String at, String kind, Object sizeMb, String status) {
        return Json.of("customerId", customerId, "at", at, "kind", kind, "sizeMb", sizeMb, "status", status);
    }

    @Test
    void registersABackup() throws Exception {
        postAs("/api/v1/backups", body("2026-12-17T17:56", "Automático", 11.2, "success"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.customerName").value("Calçados Aurora"))
                .andExpect(jsonPath("$.at").value("2026-12-17T17:56:00"))
                .andExpect(jsonPath("$.kind").value("Automático"))
                .andExpect(jsonPath("$.sizeMb").value(11.2))
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    void storesTheTimeInUtcAndSpeaksInTheApiTimeZone() throws Exception {
        String id = createBackup(customerId, "2026-12-17T17:56");

        Instant stored = backups.findById(UUID.fromString(id)).orElseThrow().getPerformedAt();
        org.junit.jupiter.api.Assertions.assertEquals(Instant.parse("2026-12-17T20:56:00Z"), stored);
    }

    @Test
    void withoutATimeItUsesTheMomentOfRegistration() throws Exception {
        postAs("/api/v1/backups", Json.of("customerId", customerId, "kind", "Manual", "sizeMb", 3, "status", "failed"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.at").value("2027-01-02T12:00:00"))
                .andExpect(jsonPath("$.kind").value("Manual"))
                .andExpect(jsonPath("$.status").value("failed"));
    }

    @Test
    void acceptsEveryStatusAndKind() throws Exception {
        for (String status : new String[] { "success", "local-only", "failed" }) {
            for (String kind : new String[] { "Automático", "Manual" }) {
                postAs("/api/v1/backups", body("2026-12-17T10:00", kind, 1, status))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.status").value(status))
                        .andExpect(jsonPath("$.kind").value(kind));
            }
        }
    }

    @Test
    void rejectsInvalidData() throws Exception {
        postAs("/api/v1/backups", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerId").value("Selecione o cliente."))
                .andExpect(jsonPath("$.errors.kind").value("Selecione o tipo."))
                .andExpect(jsonPath("$.errors.sizeMb").value("Informe o tamanho em MB."))
                .andExpect(jsonPath("$.errors.status").value("Selecione a situação."));
        postAs("/api/v1/backups", body("2026-12-17T10:00", "Automático", -1, "success"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.sizeMb").value("O tamanho não pode ser negativo."));
        postAs("/api/v1/backups", body("2026-12-17T10:00", "Automático", 1, "quebrado"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").value("Valor inválido para 'status'."));
        postAs("/api/v1/backups", body("ontem à tarde", "Automático", 1, "success"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.at").value("Valor inválido para 'at'."));
        postAs("/api/v1/backups", Json.of("customerId", "00000000-0000-0000-0000-000000000000", "kind", "Manual", "sizeMb", 1, "status", "success"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerId").value("O cliente informado não existe."));
    }

    @Test
    void listsTheLatestFirstAndHonoursTheLimit() throws Exception {
        String other = createCustomer("Outro cliente");
        createBackup(customerId, "2026-12-16T19:56");
        createBackup(other, "2026-12-17T17:40");
        createBackup(customerId, "2026-12-17T17:56");
        createBackup(customerId, "2026-12-05T12:10");

        getAs("/api/v1/backups")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].at").value("2026-12-17T17:56:00"))
                .andExpect(jsonPath("$[1].at").value("2026-12-17T17:40:00"))
                .andExpect(jsonPath("$[2].at").value("2026-12-16T19:56:00"))
                .andExpect(jsonPath("$[3].at").value("2026-12-05T12:10:00"));
        getAs("/api/v1/backups?limit=2").andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[1].at").value("2026-12-17T17:40:00"));
        getAs("/api/v1/backups?customerId=" + other).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void updatesAndKeepsTheTimeWhenOmitted() throws Exception {
        String id = createBackup(customerId, "2026-12-17T17:56");

        putAs("/api/v1/backups/" + id, Json.of("kind", "Manual", "sizeMb", 48.5, "status", "local-only"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.at").value("2026-12-17T17:56:00"))
                .andExpect(jsonPath("$.kind").value("Manual"))
                .andExpect(jsonPath("$.sizeMb").value(48.5))
                .andExpect(jsonPath("$.status").value("local-only"))
                .andExpect(jsonPath("$.customerId").value(customerId));
        putAs("/api/v1/backups/" + id, Json.of("at", "2026-12-18T08:00", "kind", "Manual", "sizeMb", 1, "status", "failed"))
                .andExpect(jsonPath("$.at").value("2026-12-18T08:00:00"));
    }

    @Test
    void updateValidatesAndReports404() throws Exception {
        String id = createBackup(customerId, "2026-12-17T17:56");

        putAs("/api/v1/backups/" + id, "{}").andExpect(status().isBadRequest());
        putAs("/api/v1/backups/00000000-0000-0000-0000-000000000000", Json.of("kind", "Manual", "sizeMb", 1, "status", "success"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getsAndDeletes() throws Exception {
        String id = createBackup(customerId, "2026-12-17T17:56");

        getAs("/api/v1/backups/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        getAs("/api/v1/backups/00000000-0000-0000-0000-000000000000").andExpect(status().isNotFound());
        deleteAs("/api/v1/backups/" + id).andExpect(status().isNoContent());
        getAs("/api/v1/backups/" + id).andExpect(status().isNotFound());
        deleteAs("/api/v1/backups/" + id).andExpect(status().isNotFound());
    }
}
