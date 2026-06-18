package com.boxing.ussd.scheduler;

import com.boxing.ussd.config.RateLimiterConfig;
import com.boxing.ussd.repository.UssdSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class SessionCleanupScheduler {

    private final UssdSessionRepository sessionRepository;
    private final RateLimiterConfig rateLimiterConfig;

    @Scheduled(fixedRate = 600000)
    public void cleanExpiredSessions() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(5);
        sessionRepository.deleteExpiredSessions(cutoff);
        log.info("Cleaned up expired USSD sessions");
    }

    @Scheduled(fixedRate = 3600000)
    public void cleanRateLimiter() {
        rateLimiterConfig.cleanup();
        log.info("Cleaned up rate limiter cache");
    }
}
