package com.boxing.ussd.controller;

import com.boxing.ussd.model.Bet;
import com.boxing.ussd.model.Player;
import com.boxing.ussd.repository.BetRepository;
import com.boxing.ussd.repository.PlayerRepository;
import com.boxing.ussd.repository.GameRoundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PlayerRepository playerRepository;
    private final BetRepository betRepository;
    private final GameRoundRepository gameRoundRepository;

    // ── All users ──────────────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        List<Player> players = playerRepository.findAll();
        List<Map<String, Object>> result = players.stream().map(p -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", p.getId());
            map.put("phone", p.getPhoneNumber());
            map.put("status", p.getStatus());
            map.put("registeredAt", p.getCreatedAt());
            map.put("lastActive", p.getLastActive());
            return map;
        }).toList();

        Map<String, Object> response = new HashMap<>();
        response.put("totalUsers", result.size());
        response.put("users", result);
        return ResponseEntity.ok(response);
    }

    // ── Single user details ────────────────────────────────
    @GetMapping("/users/{phone}")
    public ResponseEntity<?> getUserByPhone(@PathVariable String phone) {
        return playerRepository.findByPhoneNumber(phone)
            .map(p -> {
                List<Bet> bets = betRepository
                    .findByPhoneNumberOrderByPlacedAtDesc(phone);

                int totalBets    = bets.size();
                int totalStaked  = bets.stream().mapToInt(Bet::getAmount).sum();
                int totalWon     = bets.stream()
                    .filter(Bet::isWon).mapToInt(Bet::getPayout).sum();
                long pendingBets = bets.stream()
                    .filter(b -> b.getStatus().name().equals("PENDING")).count();
                long wonBets     = bets.stream()
                    .filter(b -> b.getStatus().name().equals("WON")).count();
                long lostBets    = bets.stream()
                    .filter(b -> b.getStatus().name().equals("LOST")).count();

                Map<String, Object> map = new HashMap<>();
                map.put("phone", p.getPhoneNumber());
                map.put("status", p.getStatus());
                map.put("registeredAt", p.getCreatedAt());
                map.put("lastActive", p.getLastActive());
                map.put("totalBets", totalBets);
                map.put("totalStaked", "Ksh. " + totalStaked);
                map.put("totalWon", "Ksh. " + totalWon);
                map.put("pendingBets", pendingBets);
                map.put("wonBets", wonBets);
                map.put("lostBets", lostBets);
                map.put("recentBets", bets.stream().limit(10).map(b -> {
                    Map<String, Object> bmap = new HashMap<>();
                    bmap.put("box", b.getBoxNumber());
                    bmap.put("amount", "Ksh. " + b.getAmount());
                    bmap.put("odds", b.getOdds());
                    bmap.put("status", b.getStatus());
                    bmap.put("payout", "Ksh. " + b.getPayout());
                    bmap.put("placedAt", b.getPlacedAt());
                    return bmap;
                }).toList());
                return ResponseEntity.ok(map);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // ── All bets ───────────────────────────────────────────
    @GetMapping("/bets")
    public ResponseEntity<?> getAllBets() {
        List<Bet> bets = betRepository.findAll();

        int totalStaked  = bets.stream().mapToInt(Bet::getAmount).sum();
        int totalPayouts = bets.stream().mapToInt(Bet::getPayout).sum();
        long pending     = bets.stream()
            .filter(b -> b.getStatus().name().equals("PENDING")).count();
        long won         = bets.stream()
            .filter(b -> b.getStatus().name().equals("WON")).count();
        long lost        = bets.stream()
            .filter(b -> b.getStatus().name().equals("LOST")).count();

        Map<String, Object> response = new HashMap<>();
        response.put("totalBets", bets.size());
        response.put("totalStaked", "Ksh. " + totalStaked);
        response.put("totalPayouts", "Ksh. " + totalPayouts);
        response.put("pendingBets", pending);
        response.put("wonBets", won);
        response.put("lostBets", lost);
        response.put("bets", bets.stream().map(b -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", b.getId());
            map.put("phone", b.getPhoneNumber());
            map.put("box", b.getBoxNumber());
            map.put("amount", "Ksh. " + b.getAmount());
            map.put("odds", b.getOdds());
            map.put("status", b.getStatus());
            map.put("won", b.isWon());
            map.put("payout", "Ksh. " + b.getPayout());
            map.put("placedAt", b.getPlacedAt());
            return map;
        }).toList());
        return ResponseEntity.ok(response);
    }

    // ── All game rounds ────────────────────────────────────
    @GetMapping("/rounds")
    public ResponseEntity<?> getAllRounds() {
        var rounds = gameRoundRepository.findAll();
        Map<String, Object> response = new HashMap<>();
        response.put("totalRounds", rounds.size());
        response.put("rounds", rounds.stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("winningBox", r.getWinningBox());
            map.put("winnerPhone", r.getWinnerPhone());
            map.put("winnerPayout", "Ksh. " + r.getWinnerPayout());
            map.put("status", r.getStatus());
            map.put("createdAt", r.getCreatedAt());
            map.put("resolvedAt", r.getResolvedAt());
            return map;
        }).toList());
        return ResponseEntity.ok(response);
    }

    // ── Dashboard summary ──────────────────────────────────
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        long totalUsers  = playerRepository.count();
        long totalBets   = betRepository.count();
        List<Bet> allBets = betRepository.findAll();
        int totalStaked  = allBets.stream().mapToInt(Bet::getAmount).sum();
        int totalPayouts = allBets.stream().mapToInt(Bet::getPayout).sum();
        long totalRounds = gameRoundRepository.count();

        Map<String, Object> map = new HashMap<>();
        map.put("totalUsers", totalUsers);
        map.put("totalBets", totalBets);
        map.put("totalStaked", "Ksh. " + totalStaked);
        map.put("totalPayouts", "Ksh. " + totalPayouts);
        map.put("totalRounds", totalRounds);
        map.put("revenue", "Ksh. " + (totalStaked - totalPayouts));
        return ResponseEntity.ok(map);
    }
}
