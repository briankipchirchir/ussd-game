package com.boxing.ussd.repository;

import com.boxing.ussd.model.Bet;
import com.boxing.ussd.model.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BetRepository extends JpaRepository<Bet, Long> {
    List<Bet> findByPhoneNumberOrderByPlacedAtDesc(String phoneNumber);
    List<Bet> findTop5ByPhoneNumberOrderByPlacedAtDesc(String phoneNumber);
    List<Bet> findByStatus(BetStatus status);
}
