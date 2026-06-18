package com.boxing.ussd.repository;

import com.boxing.ussd.model.UssdSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UssdSessionRepository extends JpaRepository<UssdSession, Long> {

    Optional<UssdSession> findBySessionId(String sessionId);

    void deleteBySessionId(String sessionId);

    @Modifying
    @Transactional
    @Query("DELETE FROM UssdSession s WHERE s.updatedAt < :cutoff")
    void deleteExpiredSessions(LocalDateTime cutoff);
}
