package portaladm_backend_api.utils;

import java.time.Clock;
import java.time.Duration;

import org.springframework.stereotype.Component;

import portaladm_backend_api.exception.TooManyRequestsException;

/**
 * Freio do formulário de demonstração do site, a única rota pública que grava dados:
 * no máximo {@value #PER_EMAIL} pedidos por email e {@value #IN_TOTAL} no total a cada hora.
 * O limite por email segura quem repete o mesmo cadastro; o total segura uma enxurrada de emails inventados.
 * (Não dá para limitar por IP: a API recebe os pedidos do servidor do site, todos com o mesmo IP.)
 */
@Component
public class LeadIntakeLimiter {

    public static final int PER_EMAIL = 3;
    public static final int IN_TOTAL = 100;
    private static final Duration WINDOW = Duration.ofHours(1);

    private final FixedWindowLimiter perEmail;
    private final FixedWindowLimiter total;

    public LeadIntakeLimiter(Clock clock) {
        this.perEmail = new FixedWindowLimiter(PER_EMAIL, WINDOW, clock);
        this.total = new FixedWindowLimiter(IN_TOTAL, WINDOW, clock);
    }

    /** Lança 429 se o email ou o site todo passou do limite. */
    public void acquire(String email) {
        long wait = Math.max(total.acquire("*"), perEmail.acquire(email));
        if (wait > 0) {
            throw new TooManyRequestsException(wait);
        }
    }
}
