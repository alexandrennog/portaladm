package portaladm_backend_api.utils;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Conta pedidos por chave numa janela de tempo fixa: no máximo {@code max} a cada {@code window}.
 * Fica na memória (vale para uma instância só e zera ao reiniciar). A chave some sozinha quando a janela vence.
 */
public class FixedWindowLimiter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private record Window(int count, Instant start) {
    }

    private final int max;
    private final Duration window;
    private final Clock clock;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public FixedWindowLimiter(int max, Duration window, Clock clock) {
        this.max = max;
        this.window = window;
        this.clock = clock;
    }

    /**
     * Conta mais um pedido para a chave. Devolve 0 se está dentro do limite; senão, quantos minutos
     * faltam (no mínimo 1) para a janela vencer. Pedidos recusados também contam, então insistir não adianta.
     */
    public long acquire(String key) {
        Instant now = clock.instant();
        if (windows.size() > CLEANUP_THRESHOLD) {
            windows.values().removeIf(w -> !w.start().plus(window).isAfter(now));
        }

        Window current = windows.merge(key, new Window(1, now), (old, ignored) ->
                old.start().plus(window).isAfter(now) ? new Window(old.count() + 1, old.start()) : new Window(1, now));

        if (current.count() <= max) {
            return 0;
        }
        long secondsLeft = Duration.between(now, current.start().plus(window)).getSeconds();
        return Math.max(1, (secondsLeft + 59) / 60);
    }
}
