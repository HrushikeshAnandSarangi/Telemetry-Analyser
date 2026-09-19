package com.hrushi.Telemetry.Analyser.ai;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class AiRateLimiterTest {

    private static class MutableClock extends Clock {
        long millis = 0;

        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return this; }
        public Instant instant() { return Instant.ofEpochMilli(millis); }
    }

    @Test
    void blocksAfterTheLimitAndResetsNextMinute() {
        MutableClock clock = new MutableClock();
        AiRateLimiter limiter = new AiRateLimiter(2, clock);

        assertThat(limiter.tryAcquire()).isTrue();
        assertThat(limiter.tryAcquire()).isTrue();
        assertThat(limiter.tryAcquire()).isFalse();

        clock.millis = 61_000;
        assertThat(limiter.tryAcquire()).isTrue();
    }
}
