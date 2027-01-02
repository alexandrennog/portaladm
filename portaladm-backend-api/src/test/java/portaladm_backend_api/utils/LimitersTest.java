package portaladm_backend_api.utils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.exception.TooManyRequestsException;
import portaladm_backend_api.support.MutableClock;

class LimitersTest {

    private MutableClock clock;

    @BeforeEach
    void clock() {
        clock = new MutableClock(Instant.parse("2027-01-02T15:00:00Z"), ZoneId.of("America/Fortaleza"));
    }

    @Test
    void windowAllowsUpToTheMaximumThenBlocks() {
        FixedWindowLimiter limiter = new FixedWindowLimiter(3, Duration.ofHours(1), clock);

        assertEquals(0, limiter.acquire("a"));
        assertEquals(0, limiter.acquire("a"));
        assertEquals(0, limiter.acquire("a"));
        assertEquals(60, limiter.acquire("a"));
    }

    @Test
    void windowKeysAreIndependent() {
        FixedWindowLimiter limiter = new FixedWindowLimiter(1, Duration.ofHours(1), clock);

        assertEquals(0, limiter.acquire("a"));
        assertTrue(limiter.acquire("a") > 0);
        assertEquals(0, limiter.acquire("b"));
    }

    @Test
    void windowReopensAfterItExpires() {
        FixedWindowLimiter limiter = new FixedWindowLimiter(1, Duration.ofHours(1), clock);
        limiter.acquire("a");
        assertTrue(limiter.acquire("a") > 0);

        clock.advance(Duration.ofMinutes(59));
        assertTrue(limiter.acquire("a") > 0);
        clock.advance(Duration.ofMinutes(1));
        assertEquals(0, limiter.acquire("a"));
    }

    @Test
    void refusedRequestsKeepCountingSoInsistingDoesNotHelp() {
        FixedWindowLimiter limiter = new FixedWindowLimiter(1, Duration.ofHours(1), clock);
        limiter.acquire("a");
        for (int i = 0; i < 20; i++) {
            assertTrue(limiter.acquire("a") > 0);
        }
        clock.advance(Duration.ofHours(1));
        assertEquals(0, limiter.acquire("a"));
    }

    @Test
    void reportsTheMinutesLeftRoundedUp() {
        FixedWindowLimiter limiter = new FixedWindowLimiter(1, Duration.ofHours(1), clock);
        limiter.acquire("a");

        clock.advance(Duration.ofMinutes(45));
        assertEquals(15, limiter.acquire("a"));
        clock.advance(Duration.ofMinutes(14).plusSeconds(30));
        assertEquals(1, limiter.acquire("a"));
    }

    @Test
    void intakeAllowsThreePerEmailPerHour() {
        LeadIntakeLimiter limiter = new LeadIntakeLimiter(clock);

        for (int i = 0; i < LeadIntakeLimiter.PER_EMAIL; i++) {
            assertDoesNotThrow(() -> limiter.acquire("ana@x.test"));
        }
        TooManyRequestsException error = assertThrows(TooManyRequestsException.class, () -> limiter.acquire("ana@x.test"));
        assertEquals(429, error.getStatus().value());
        assertTrue(error.getMessage().contains("60 minuto(s)"), error.getMessage());
        assertDoesNotThrow(() -> limiter.acquire("bia@x.test"));

        clock.advance(Duration.ofHours(1));
        assertDoesNotThrow(() -> limiter.acquire("ana@x.test"));
    }

    @Test
    void intakeAlsoCapsTheWholeSite() {
        LeadIntakeLimiter limiter = new LeadIntakeLimiter(clock);

        for (int i = 0; i < LeadIntakeLimiter.IN_TOTAL; i++) {
            int n = i;
            assertDoesNotThrow(() -> limiter.acquire("lead" + n + "@x.test"));
        }
        assertThrows(TooManyRequestsException.class, () -> limiter.acquire("mais-um@x.test"));

        clock.advance(Duration.ofHours(1));
        assertDoesNotThrow(() -> limiter.acquire("mais-um@x.test"));
    }
}
