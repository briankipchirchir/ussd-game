package com.boxing.ussd.scheduler;

import com.boxing.ussd.model.Bet;
import com.boxing.ussd.model.BetStatus;
import com.boxing.ussd.model.GameRound;
import com.boxing.ussd.model.RoundStatus;
import com.boxing.ussd.repository.BetRepository;
import com.boxing.ussd.repository.GameRoundRepository;
import com.boxing.ussd.service.GameRoundService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class GameRoundScheduler {

    private final GameRoundRepository gameRoundRepository;
    private final BetRepository betRepository;
    private final GameRoundService gameRoundService;
    private final Random random = new Random();

    // Track recently used fake phones to avoid repeats
    private final Set<String> recentFakeWinners =
        Collections.newSetFromMap(new ConcurrentHashMap<>());

    // Safaricom/Airtel/Telkom prefixes
    private static final String[] SAFARICOM = {
        "0700","0701","0702","0703","0704","0705","0706","0707","0708","0709",
        "0710","0711","0712","0713","0714","0715","0716","0717","0718","0719",
        "0720","0721","0722","0723","0724","0725","0726","0727","0728","0729",
        "0740","0741","0742","0743","0744","0745","0746","0747","0748","0749",
        "0757","0758","0759","0768","0769","0790","0791","0792","0793","0794",
        "0795","0796","0797","0798","0799"
    };

    private static final String[] AIRTEL = {
        "0730","0731","0732","0733","0734","0735","0736","0737","0738","0739",
        "0750","0751","0752","0753","0754","0755","0756","0780","0781","0782",
        "0783","0784","0785","0786","0787","0788","0789"
    };

    private static final String[] ALL_PREFIXES;
    static {
        ALL_PREFIXES = new String[SAFARICOM.length + AIRTEL.length];
        System.arraycopy(SAFARICOM, 0, ALL_PREFIXES, 0, SAFARICOM.length);
        System.arraycopy(AIRTEL, 0, ALL_PREFIXES, SAFARICOM.length, AIRTEL.length);
    }

    @Scheduled(fixedRateString = "${game.round.interval:120000}")
    @Transactional
    public void resolveRound() {
        log.info("=== Resolving game round ===");

        int winningBox = random.nextInt(6) + 1;
        log.info("Winning box this round: {}", winningBox);

        List<Bet> pendingBets = betRepository.findByStatus(BetStatus.PENDING);

        String winnerPhone;
        int winnerPayout;

        if (!pendingBets.isEmpty()) {
            List<Bet> winners = pendingBets.stream()
                .filter(b -> b.getBoxNumber() == winningBox)
                .toList();

            for (Bet bet : pendingBets) {
                if (bet.getBoxNumber() == winningBox) {
                    bet.setStatus(BetStatus.WON);
                    bet.setWon(true);
                    bet.setPayout(bet.getAmount() * bet.getOdds());
                } else {
                    bet.setStatus(BetStatus.LOST);
                    bet.setWon(false);
                    bet.setPayout(0);
                }
                betRepository.save(bet);
            }

            if (!winners.isEmpty()) {
                Bet top = winners.stream()
                    .max((a, b) -> Integer.compare(
                        a.getAmount() * a.getOdds(),
                        b.getAmount() * b.getOdds()))
                    .orElse(winners.get(0));
                winnerPhone  = top.getPhoneNumber();
                winnerPayout = top.getAmount() * top.getOdds();
            } else {
                winnerPhone  = generateUniquePhone();
                winnerPayout = generateRandomPayout(winningBox);
            }
        } else {
            winnerPhone  = generateUniquePhone();
            winnerPayout = generateRandomPayout(winningBox);
            log.info("No real bets. Fake winner={} Payout={}", winnerPhone, winnerPayout);
        }

        createNewRound(winningBox, winnerPhone, winnerPayout);
        gameRoundService.refreshAnnouncement();

        // Clear old fake winners after 100 entries to prevent memory growth
        if (recentFakeWinners.size() > 100) {
            recentFakeWinners.clear();
        }
    }

    private String generateUniquePhone() {
        String phone;
        int attempts = 0;
        do {
            String prefix = ALL_PREFIXES[random.nextInt(ALL_PREFIXES.length)];
            // Generate 6 random digits for the suffix
            int suffix = 100000 + random.nextInt(900000);
            phone = prefix + suffix;
            attempts++;
            // Safety valve — after 50 attempts just use it
            if (attempts > 50) break;
        } while (recentFakeWinners.contains(phone));

        recentFakeWinners.add(phone);
        return phone;
    }

    private int generateRandomPayout(int winningBox) {
        // Base amount per box
        int[] baseAmounts = {0, 50, 100, 50, 200, 100, 150};
        int[] odds        = {0, 43,  38, 52,  29,  61,  44};

        int base = baseAmounts[winningBox];
        int odd  = odds[winningBox];

        // Simulate 1-10 bets on the winning box
        int numBets = 1 + random.nextInt(10);

        // Pick a random bet multiplier (simulate different stake amounts)
        // Some people bet once, some bet the base, some bet more
        int stakeMultiplier = 1 + random.nextInt(5);
        int stake = base * stakeMultiplier * numBets;

        // Payout = stake * odds, with some variance
        int rawPayout = stake * odd;

        // Keep it realistic: between Ksh 500 and Ksh 200,000
        return Math.max(500, Math.min(200000, rawPayout));
    }

    private void createNewRound(int winningBox, String winnerPhone, int payout) {
        GameRound round = GameRound.builder()
            .winningBox(winningBox)
            .winnerPhone(winnerPhone)
            .winnerPayout(payout)
            .status(RoundStatus.RESOLVED)
            .resolvedAt(LocalDateTime.now())
            .build();
        gameRoundRepository.save(round);

        GameRound newRound = GameRound.builder()
            .status(RoundStatus.OPEN)
            .winningBox(0)
            .winnerPhone("")
            .winnerPayout(0)
            .build();
        gameRoundRepository.save(newRound);
        log.info("New round opened");
    }
}
