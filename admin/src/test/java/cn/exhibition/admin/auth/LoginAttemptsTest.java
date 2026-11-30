package cn.exhibition.admin.auth;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptsTest {

    private Instant now = Instant.parse("2026-11-30T00:00:00Z");

    private final LoginAttempts attempts = new LoginAttempts(new Clock() {
        @Override
        public ZoneId getZone() {
            return ZoneId.systemDefault();
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    });

    @Test
    void locksFifteenMinutesAfterFiveFailures_thenCountsAgain() {
        for (int i = 0; i < 4; i++) {
            attempts.fail("ip");
        }
        assertThat(attempts.lockRemaining("ip")).isZero();

        attempts.fail("ip");
        assertThat(attempts.lockRemaining("ip")).isEqualTo(Duration.ofMinutes(15));

        now = now.plus(Duration.ofMinutes(14));
        assertThat(attempts.lockRemaining("ip")).isEqualTo(Duration.ofMinutes(1));

        // 锁定到期后重新计数：再失败一次不会立刻锁定
        now = now.plus(Duration.ofMinutes(1));
        assertThat(attempts.lockRemaining("ip")).isZero();
        attempts.fail("ip");
        assertThat(attempts.lockRemaining("ip")).isZero();
    }

    @Test
    void successClearsFailures() {
        for (int i = 0; i < 4; i++) {
            attempts.fail("ip");
        }
        attempts.succeed("ip");
        attempts.fail("ip");
        assertThat(attempts.lockRemaining("ip")).isZero();
    }
}
