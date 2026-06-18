package com.boxing.ussd.repository;

import com.boxing.ussd.model.Fight;
import com.boxing.ussd.model.FightStatus;
import com.boxing.ussd.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FightRepository extends JpaRepository<Fight, Long> {

    List<Fight> findByChallenger(Player challenger);

    List<Fight> findByOpponent(Player opponent);

    Optional<Fight> findByIdAndStatus(Long id, FightStatus status);

    List<Fight> findByChallengerOrOpponentOrderByStartedAtDesc(Player challenger, Player opponent);
}
