package portaladm_backend_api.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.exception.TooManyAttemptsException;

class LoginAttemptLimiterTest {

    private LoginAttemptLimiter limiter;

    @BeforeEach
    void setUp() {
        limiter = new LoginAttemptLimiter();
    }

    @Test
    @DisplayName("permite as primeiras tentativas e bloqueia a seguinte")
    void blocksAfterMaxAttempts() {
        for (int i = 0; i < LoginAttemptLimiter.MAX_ATTEMPTS; i++) {
            limiter.acquire("ana@x.com");
        }
        TooManyAttemptsException error = assertThrows(TooManyAttemptsException.class, () -> limiter.acquire("ana@x.com"));

        assertEquals(429, error.getStatus().value());
        assertTrue(error.getMessage().contains("minuto"));
    }

    @Test
    @DisplayName("continua bloqueando nas tentativas seguintes")
    void staysBlocked() {
        for (int i = 0; i < LoginAttemptLimiter.MAX_ATTEMPTS; i++) {
            limiter.acquire("ana@x.com");
        }
        assertThrows(TooManyAttemptsException.class, () -> limiter.acquire("ana@x.com"));
        assertThrows(TooManyAttemptsException.class, () -> limiter.acquire("ana@x.com"));
    }

    @Test
    @DisplayName("reset zera a contagem")
    void resetClearsCounter() {
        for (int i = 0; i < LoginAttemptLimiter.MAX_ATTEMPTS; i++) {
            limiter.acquire("ana@x.com");
        }
        limiter.reset("ana@x.com");

        for (int i = 0; i < LoginAttemptLimiter.MAX_ATTEMPTS; i++) {
            limiter.acquire("ana@x.com");
        }
    }

    @Test
    @DisplayName("cada email tem a sua própria contagem")
    void keysAreIndependent() {
        for (int i = 0; i < LoginAttemptLimiter.MAX_ATTEMPTS; i++) {
            limiter.acquire("ana@x.com");
        }
        assertThrows(TooManyAttemptsException.class, () -> limiter.acquire("ana@x.com"));

        limiter.acquire("bruno@x.com");
    }

    @Test
    @DisplayName("tentativas simultâneas também respeitam o limite")
    void concurrentAttemptsRespectLimit() throws Exception {
        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger allowed = new AtomicInteger();
        AtomicInteger blocked = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    go.await();
                    limiter.acquire("ana@x.com");
                    allowed.incrementAndGet();
                } catch (TooManyAttemptsException e) {
                    blocked.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        ready.await();
        go.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));

        assertEquals(LoginAttemptLimiter.MAX_ATTEMPTS, allowed.get());
        assertEquals(threads - LoginAttemptLimiter.MAX_ATTEMPTS, blocked.get());
    }
}
