package com.hrushi.Telemetry.Analyser.ai;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;

/** Fixed-window limiter that caps how many model calls the API can trigger per minute. */
@Component
public class AiRateLimiter {
    private final int maxPerMinute;
    private final Clock clock;
    private long windowStartMinute = -1;
    private int used;

    @Autowired
    public AiRateLimiter(AiProperties props) {
        this(props.getMaxRequestsPerMinute(), Clock.systemUTC());
    }

    AiRateLimiter(int maxPerMinute, Clock clock) {
        this.maxPerMinute = maxPerMinute;
        this.clock = clock;
    }

    public synchronized boolean tryAcquire() {
        long minute = clock.millis() / 60_000;
        if (minute != windowStartMinute) {
            windowStartMinute = minute;
            used = 0;
        }
        if (used >= maxPerMinute) {
            return false;
        }
        used++;
        return true;
    }
}
