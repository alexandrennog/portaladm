package portaladm_backend_api.utils;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import portaladm_backend_api.exception.TooManyAttemptsException;

/**
 * Trava tentativas de senha em excesso: no máximo {@value #MAX_ATTEMPTS} por email a cada 15 minutos.
 * A tentativa é contada ANTES de conferir a senha, então pedidos simultâneos também respeitam o limite.
 * Login certo zera a contagem.
 *
 * É por email (e não por IP) porque a API recebe os pedidos do servidor do painel, não do navegador:
 * todos chegariam com o mesmo IP. Fica na memória: vale para uma instância só e zera ao reiniciar.
 * Com mais de uma instância, mova para Redis ou para o banco.
 */
@Component
public class LoginAttemptLimiter {

    public static final int MAX_ATTEMPTS = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int CLEANUP_THRESHOLD = 10_000;

    private record Attempts(int count, Instant windowStart) {
    }

    private final ConcurrentHashMap<String, Attempts> attempts = new ConcurrentHashMap<>();

    /** Conta mais uma tentativa para a chave. Lança 429 se passou do limite. */
    public void acquire(String key) {
        Instant now = Instant.now();
        if (attempts.size() > CLEANUP_THRESHOLD) {
            attempts.values().removeIf(a -> !a.windowStart().plus(WINDOW).isAfter(now));
        }

        Attempts current = attempts.merge(key, new Attempts(1, now), (old, ignored) ->
                old.windowStart().plus(WINDOW).isAfter(now)
                        ? new Attempts(old.count() + 1, old.windowStart())
                        : new Attempts(1, now));

        if (current.count() > MAX_ATTEMPTS) {
            long minutes = Math.max(1, Duration.between(now, current.windowStart().plus(WINDOW)).toMinutes() + 1);
            throw new TooManyAttemptsException(minutes);
        }
    }

    /** Login certo: apaga as tentativas da chave. */
    public void reset(String key) {
        attempts.remove(key);
    }
}
