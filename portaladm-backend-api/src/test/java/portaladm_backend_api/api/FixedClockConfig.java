package portaladm_backend_api.api;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Nos testes de integração "hoje" é sempre 02/01/2027 12:00 em Fortaleza (UTC-3), para as validades
 * e os horários dos testes não dependerem do dia em que rodam.
 */
@TestConfiguration
public class FixedClockConfig {

    public static final ZoneId ZONE = ZoneId.of("America/Fortaleza");
    public static final Instant NOW = Instant.parse("2027-01-02T15:00:00Z");

    @Bean
    @Primary
    public Clock fixedClock() {
        return Clock.fixed(NOW, ZONE);
    }
}
