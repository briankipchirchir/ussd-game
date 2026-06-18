package com.boxing.ussd.service;

import com.boxing.ussd.model.UssdSession;
import com.boxing.ussd.repository.UssdSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UssdSessionService {

    private final UssdSessionRepository sessionRepository;

    public Optional<UssdSession> getSession(String sessionId) {
        return sessionRepository.findBySessionId(sessionId);
    }

    @Transactional
    public UssdSession saveSession(String sessionId, String phoneNumber, String menu, String data) {
        UssdSession session = sessionRepository.findBySessionId(sessionId)
                .orElse(UssdSession.builder()
                        .sessionId(sessionId)
                        .phoneNumber(phoneNumber)
                        .build());
        session.setCurrentMenu(menu);
        session.setSessionData(data);
        return sessionRepository.save(session);
    }

    @Transactional
    public void endSession(String sessionId) {
        sessionRepository.deleteBySessionId(sessionId);
    }
}
