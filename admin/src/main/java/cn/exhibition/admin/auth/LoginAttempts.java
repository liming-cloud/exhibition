package cn.exhibition.admin.auth;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败限制：同一 IP 连续失败 5 次锁定 15 分钟，登录成功清零（内存计数，重启后清空）
 */
@Component
public class LoginAttempts {

    private static final int MAX_FAILURES = 5;

    private static final Duration LOCK = Duration.ofMinutes(15);

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    private final Clock clock;

    public LoginAttempts() {
        this(Clock.systemDefaultZone());
    }

    LoginAttempts(Clock clock) {
        this.clock = clock;
    }

    /**
     * 剩余锁定时长，未锁定返回 0
     */
    public Duration lockRemaining(String ip) {
        Attempt attempt = attempts.get(ip);
        if (attempt == null || attempt.lockedUntil() == null) {
            return Duration.ZERO;
        }
        Duration remaining = Duration.between(clock.instant(), attempt.lockedUntil());
        return remaining.isNegative() ? Duration.ZERO : remaining;
    }

    public void fail(String ip) {
        attempts.compute(ip, (key, attempt) -> {
            // 锁定到期后重新计数
            int failures = attempt == null || attempt.lockedUntil() != null ? 1 : attempt.failures() + 1;
            return failures >= MAX_FAILURES ? new Attempt(0, clock.instant().plus(LOCK)) : new Attempt(failures, null);
        });
    }

    public void succeed(String ip) {
        attempts.remove(ip);
    }

    private record Attempt(int failures, Instant lockedUntil) {
    }
}
