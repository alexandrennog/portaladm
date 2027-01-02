package portaladm_backend_api.dateBase.Model;

import com.fasterxml.jackson.annotation.JsonValue;

/** Situação da licença. Não é gravada: sai da validade e do bloqueio (veja {@link License#statusOn}). */
public enum LicenseStatus {

    ACTIVE("active"),
    EXPIRING("expiring"),
    EXPIRED("expired"),
    BLOCKED("blocked");

    private final String wire;

    LicenseStatus(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }
}
