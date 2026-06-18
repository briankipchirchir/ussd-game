package com.boxing.ussd.config;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiterConfig {

    private final ConcurrentHashMap<String, long[]> requestCounts
        = new ConcurrentHashMap<>();

    // 20 requests per minute per phone — enough for normal use
    // A real user does max 3-4 requests per session
    private static final int MAX_REQUESTS_PER_MINUTE = 20;
    private static final long WINDOW_SECONDS = 60;

    public boolean isAllowed(String phoneNumber) {
        long now = Instant.now().getEpochSecond();

        requestCounts.compute(phoneNumber, (phone, data) -> {
            if (data == null || (now - data[1]) >= WINDOW_SECONDS) {
                return new long[]{1, now};
            }
            data[0]++;
            return data;
        });

        long[] data = requestCounts.get(phoneNumber);
        return data[0] <= MAX_REQUESTS_PER_MINUTE;
    }

    public void cleanup() {
        long now = Instant.now().getEpochSecond();
        requestCounts.entrySet().removeIf(e ->
            (now - e.getValue()[1]) >= WINDOW_SECONDS * 2
        );
    }
}
