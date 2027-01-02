package portaladm_backend_api.dateBase.Model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Etapa do lead no funil, na ordem: new, contacted, demo, won, lost. */
public enum LeadStatus {

    NEW("new"),
    CONTACTED("contacted"),
    DEMO("demo"),
    WON("won"),
    LOST("lost");

    private final String wire;

    LeadStatus(String wire) {
        this.wire = wire;
    }

    @JsonValue
    public String wire() {
        return wire;
    }

    @JsonCreator
    public static LeadStatus fromWire(String value) {
        String text = value == null ? "" : value.strip();
        for (LeadStatus status : values()) {
            if (status.wire.equalsIgnoreCase(text) || status.name().equalsIgnoreCase(text)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Situação de lead inválida: " + value);
    }
}
