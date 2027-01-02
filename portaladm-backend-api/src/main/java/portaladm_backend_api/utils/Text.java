package portaladm_backend_api.utils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;

/** Pequenos ajustes de texto e de data que os DTOs repetem. */
public final class Text {

    private Text() {
    }

    /** Sem espaços nas pontas. Nulo continua nulo (a validação do campo reclama depois). */
    public static String strip(String value) {
        return value == null ? null : value.strip();
    }

    /** Sem espaços nas pontas e em minúsculas ("Ana@X.com" e "ana@x.com" são o mesmo email). */
    public static String email(String value) {
        return value == null ? null : value.strip().toLowerCase(Locale.ROOT);
    }

    /** Momento gravado (UTC) -> horário de parede no fuso da API, que é como o painel lê e escreve. */
    public static LocalDateTime local(Instant instant, ZoneId zone) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, zone);
    }
}
