package com.boxing.ussd.repository;

import com.boxing.ussd.model.GameRound;
import com.boxing.ussd.model.RoundStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GameRoundRepository extends JpaRepository<GameRound, Long> {
    Optional<GameRound> findTopByStatusOrderByCreatedAtDesc(RoundStatus status);
    Optional<GameRound> findTopByStatusAndWinnerPayoutGreaterThanOrderByResolvedAtDesc(
        RoundStatus status, int payout);
}
