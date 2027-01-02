package portaladm_backend_api.dateBase.Model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Plano da licença. No JSON vai o nome em português ("Básico"), o mesmo que o painel mostra. */
public enum LicensePlan {

    BASICO("Básico"),
    PROFISSIONAL("Profissional"),
    REDE("Rede");

    private final String label;

    LicensePlan(String label) {
        this.label = label;
    }

    @JsonValue
    public String label() {
        return label;
    }

    /** Aceita o nome em português ou o nome do enum, sem diferenciar maiúsculas. */
    @JsonCreator
    public static LicensePlan fromLabel(String value) {
        String text = value == null ? "" : value.strip();
        for (LicensePlan plan : values()) {
            if (plan.label.equalsIgnoreCase(text) || plan.name().equalsIgnoreCase(text)) {
                return plan;
            }
        }
        throw new IllegalArgumentException("Plano inválido: " + value);
    }
}
