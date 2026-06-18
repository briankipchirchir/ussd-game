package com.boxing.ussd.service;

import com.boxing.ussd.dto.FightResultDTO;
import com.boxing.ussd.model.Fight;
import com.boxing.ussd.model.FightStatus;
import com.boxing.ussd.model.Player;
import com.boxing.ussd.repository.FightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class FightService {

    private final FightRepository fightRepository;
    private final PlayerService playerService;
    private final Random random = new Random();

    @Transactional
    public FightResultDTO startFight(Player challenger, Player opponent) {
        StringBuilder log = new StringBuilder();
        int challengerHp = challenger.getHealth();
        int opponentHp = opponent.getHealth();
        int round = 0;

        while (challengerHp > 0 && opponentHp > 0 && round < 10) {
            round++;

            // Challenger attacks
            int challengerDmg = Math.max(1, challenger.getAttackPower()
                    - opponent.getDefensePower() / 2
                    + random.nextInt(5));
            opponentHp -= challengerDmg;
            log.append("Rd").append(round).append(": ")
               .append(challenger.getName()).append(" hits for ").append(challengerDmg).append(". ");

            if (opponentHp <= 0) break;

            // Opponent attacks
            int opponentDmg = Math.max(1, opponent.getAttackPower()
                    - challenger.getDefensePower() / 2
                    + random.nextInt(5));
            challengerHp -= opponentDmg;
            log.append(opponent.getName()).append(" hits for ").append(opponentDmg).append(". ");
        }

        boolean challengerWon = challengerHp > opponentHp;
        Player winner = challengerWon ? challenger : opponent;
        Player loser = challengerWon ? opponent : challenger;

        // Save fight record
        Fight fight = Fight.builder()
                .challenger(challenger)
                .opponent(opponent)
                .winner(winner)
                .rounds(round)
                .fightLog(log.toString())
                .status(FightStatus.COMPLETED)
                .endedAt(LocalDateTime.now())
                .build();
        fightRepository.save(fight);

        // Update player stats
        playerService.recordWin(winner);
        playerService.recordLoss(loser);

        return FightResultDTO.builder()
                .winnerName(winner.getName())
                .loserName(loser.getName())
                .rounds(round)
                .fightLog(log.toString())
                .coinsEarned(20)
                .build();
    }
}
