package portaladm_backend_api.utils;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Relógio único da aplicação. Os services pedem a hora a ele (e não a {@code Instant.now()}), então os
 * testes podem fixar o dia. O fuso também define em que horário a API fala com o painel: as datas com hora
 * saem e entram no fuso de {@code portaladm.zone} (padrão: Fortaleza), enquanto o banco guarda em UTC.
 */
@Configuration
public class TimeConfig {

    @Bean
    public Clock clock(@Value("${portaladm.zone:America/Fortaleza}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }
}
