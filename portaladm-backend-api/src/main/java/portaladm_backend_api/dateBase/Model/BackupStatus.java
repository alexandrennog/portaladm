package portaladm_backend_api.dateBase.Model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Resultado do backup. No JSON: "success" (local e nuvem), "local-only" ou "failed". */
public enum BackupStatus {

    SUCCESS("success"),
    LOCAL_ONLY("local-only"),
    FAILED("failed");

    private final String wire;

    BackupStatus(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    /** Aceita "local-only" e também "LOCAL_ONLY". */
    @JsonCreator
    public static BackupStatus fromWire(String value) {
        String text = value == null ? "" : value.strip();
        for (BackupStatus status : values()) {
            if (status.wire.equalsIgnoreCase(text) || status.name().equalsIgnoreCase(text)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Situação de backup inválida: " + value);
    }
}
