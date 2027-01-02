package um.tesoreria.core.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Límite de intentos fallidos de login por usuario (ventana deslizante simple con
 * expiración por escritura). Al superar {@code app.security.login.max-attempts} bloquea
 * nuevos intentos de ese login durante {@code app.security.login.lock-minutes}.
 */
@Component
public class LoginAttemptService {

    private final int maxAttempts;
    private final Duration lockDuration;
    private final Cache<String, AttemptState> attempts;

    public LoginAttemptService(
            @Value("${app.security.login.max-attempts:5}") int maxAttempts,
            @Value("${app.security.login.lock-minutes:15}") long lockMinutes) {
        this.maxAttempts = Math.max(1, maxAttempts);
        this.lockDuration = Duration.ofMinutes(Math.max(1, lockMinutes));
        this.attempts = Caffeine.newBuilder()
                .expireAfterWrite(this.lockDuration)
                .maximumSize(100_000)
                .build();
    }

    public boolean isBlocked(String login) {
        if (login == null || login.isBlank()) {
            return false;
        }
        AttemptState state = attempts.getIfPresent(key(login));
        return state != null && state.failures.get() >= maxAttempts;
    }

    public void onFailure(String login) {
        if (login == null || login.isBlank()) {
            return;
        }
        attempts.asMap().compute(key(login), (k, current) -> {
            AttemptState state = current != null ? current : new AttemptState();
            state.failures.incrementAndGet();
            return state;
        });
    }

    public void onSuccess(String login) {
        if (login == null || login.isBlank()) {
            return;
        }
        attempts.invalidate(key(login));
    }

    public int remainingAttempts(String login) {
        if (login == null || login.isBlank()) {
            return maxAttempts;
        }
        AttemptState state = attempts.getIfPresent(key(login));
        int used = state != null ? state.failures.get() : 0;
        return Math.max(0, maxAttempts - used);
    }

    private String key(String login) {
        return login.trim().toLowerCase(Locale.ROOT);
    }

    private static final class AttemptState {
        private final AtomicInteger failures = new AtomicInteger();
    }
}
