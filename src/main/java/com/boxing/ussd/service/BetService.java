package com.boxing.ussd.service;

import com.boxing.ussd.model.Bet;
import com.boxing.ussd.model.BetStatus;
import com.boxing.ussd.repository.BetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BetService {

    private final BetRepository betRepository;

    @Transactional
    public Bet placeBet(String phoneNumber, int boxNumber, int amount, int odds) {
        Bet bet = Bet.builder()
                .phoneNumber(phoneNumber)
                .boxNumber(boxNumber)
                .amount(amount)
                .odds(odds)
                .status(BetStatus.PENDING)
                .won(false)
                .payout(0)
                .build();
        return betRepository.save(bet);
    }

    public List<Bet> getRecentBets(String phoneNumber) {
        return betRepository.findTop5ByPhoneNumberOrderByPlacedAtDesc(phoneNumber);
    }
}
