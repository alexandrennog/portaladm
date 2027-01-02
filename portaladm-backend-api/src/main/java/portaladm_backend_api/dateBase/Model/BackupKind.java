package portaladm_backend_api.dateBase.Model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Quem fez o backup. No JSON vai "Automático" ou "Manual". */
public enum BackupKind {

    AUTOMATIC("Automático"),
    MANUAL("Manual");

    private final String label;

    BackupKind(String label) {
        this.label = label;
    }

    @JsonValue
    public String label() {
        return label;
    }

    @JsonCreator
    public static BackupKind fromLabel(String value) {
        String text = value == null ? "" : value.strip();
        for (BackupKind kind : values()) {
            if (kind.label.equalsIgnoreCase(text) || kind.name().equalsIgnoreCase(text)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("Tipo de backup inválido: " + value);
    }
}
