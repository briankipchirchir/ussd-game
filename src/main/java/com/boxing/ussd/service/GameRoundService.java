package com.boxing.ussd.service;

import com.boxing.ussd.model.GameRound;
import com.boxing.ussd.model.RoundStatus;
import com.boxing.ussd.repository.GameRoundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class GameRoundService {

    private final GameRoundRepository gameRoundRepository;

    private final AtomicReference<String> cachedAnnouncement =
        new AtomicReference<>("Karibu! Chagua sanduku lako na ushinde!");

    public String getWinnerAnnouncement() {
        return cachedAnnouncement.get();
    }

    public void refreshAnnouncement() {
        // Only look at RESOLVED rounds with actual winners
        gameRoundRepository.findAll().stream()
            .filter(r -> r.getStatus() == RoundStatus.RESOLVED)
            .filter(r -> r.getWinnerPhone() != null && !r.getWinnerPhone().equals("N/A"))
            .filter(r -> r.getWinnerPayout() > 0)
            .max((a, b) -> a.getResolvedAt().compareTo(b.getResolvedAt()))
            .ifPresent(round -> {
                String masked = maskPhone(round.getWinnerPhone());
                String msg = masked + " ameshinda Ksh. " +
                             String.format("%,d", round.getWinnerPayout()) +
                             " kwa box " + round.getWinningBox();
                cachedAnnouncement.set(msg);
            });
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) return "0***";
        phone = phone.trim();
        return phone.substring(0, 4) + "***" +
               phone.substring(phone.length() - 3);
    }

    public Optional<GameRound> getCurrentOpenRound() {
        return gameRoundRepository
            .findTopByStatusOrderByCreatedAtDesc(RoundStatus.OPEN);
    }
}
