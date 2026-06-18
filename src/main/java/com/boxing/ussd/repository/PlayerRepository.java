package com.boxing.ussd.repository;

import com.boxing.ussd.model.Player;
import com.boxing.ussd.model.PlayerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumber(String phoneNumber);

    List<Player> findByStatus(PlayerStatus status);

    @Query("SELECT p FROM Player p ORDER BY p.wins DESC LIMIT 10")
    List<Player> findTop10ByWins();

    @Query("SELECT p FROM Player p WHERE p.status = 'ACTIVE' AND p.phoneNumber != :phoneNumber ORDER BY FUNCTION('RANDOM') LIMIT 1")
    Optional<Player> findRandomOpponent(String phoneNumber);
}
