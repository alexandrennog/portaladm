package portaladm_backend_api.dateBase;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import portaladm_backend_api.dateBase.Model.Customer;
import portaladm_backend_api.dateBase.Model.Terminal;
import portaladm_backend_api.support.Reflect;

class TerminalTest {

    private static final Instant NOW = Instant.parse("2027-01-02T15:00:00Z");

    private static Terminal seenAt(Instant lastSeen) {
        Terminal terminal = new Terminal(new Customer("A", "B", "C", "d@e.test", null), "Loja", "CAIXA 01", "1.0");
        Reflect.set(terminal, "lastSeen", lastSeen);
        return terminal;
    }

    @Test
    void neverSeenIsOffline() {
        assertFalse(seenAt(null).isOnlineAt(NOW));
    }

    @Test
    void onlineOnlyInsideTheFifteenMinuteWindow() {
        assertTrue(seenAt(NOW).isOnlineAt(NOW));
        assertTrue(seenAt(NOW.minus(Duration.ofMinutes(14)).minusSeconds(59)).isOnlineAt(NOW));
        assertFalse(seenAt(NOW.minus(Duration.ofMinutes(15))).isOnlineAt(NOW));
        assertFalse(seenAt(NOW.minus(Duration.ofHours(3))).isOnlineAt(NOW));
    }

    @Test
    void aClockSkewedTerminalFromTheFutureCountsAsOnline() {
        assertTrue(seenAt(NOW.plusSeconds(30)).isOnlineAt(NOW));
    }
}
