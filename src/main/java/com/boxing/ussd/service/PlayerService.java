package com.boxing.ussd.service;

import com.boxing.ussd.model.Player;
import com.boxing.ussd.model.PlayerStatus;
import com.boxing.ussd.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;

    // In-memory cache of registered phones — avoids DB hit on every USSD dial
    private final Set<String> registeredPhones =
        Collections.newSetFromMap(new ConcurrentHashMap<>());

    public boolean isRegistered(String phoneNumber) {
        if (registeredPhones.contains(phoneNumber)) return true;
        boolean exists = playerRepository.existsByPhoneNumber(phoneNumber);
        if (exists) registeredPhones.add(phoneNumber);
        return exists;
    }

    @Transactional
    public Player register(String phoneNumber, String name) {
        Player player = Player.builder()
                .phoneNumber(phoneNumber)
                .name(name)
                .level(1)
                .health(100)
                .attackPower(10)
                .defensePower(5)
                .coins(50)
                .status(PlayerStatus.ACTIVE)
                .build();
        Player saved = playerRepository.save(player);
        registeredPhones.add(phoneNumber);
        return saved;
    }

    public Optional<Player> findByPhone(String phoneNumber) {
        return playerRepository.findByPhoneNumber(phoneNumber);
    }

    public List<Player> getLeaderboard() {
        return playerRepository.findTop10ByWins();
    }

    public Optional<Player> findRandomOpponent(String phoneNumber) {
        return playerRepository.findRandomOpponent(phoneNumber);
    }

    @Transactional
    public void recordWin(Player player) {
        player.setWins(player.getWins() + 1);
        player.setTotalFights(player.getTotalFights() + 1);
        player.setCoins(player.getCoins() + 20);
        player.setStatus(PlayerStatus.ACTIVE);
        levelUp(player);
        playerRepository.save(player);
    }

    @Transactional
    public void recordLoss(Player player) {
        player.setLosses(player.getLosses() + 1);
        player.setTotalFights(player.getTotalFights() + 1);
        player.setCoins(Math.max(0, player.getCoins() - 5));
        player.setStatus(PlayerStatus.ACTIVE);
        playerRepository.save(player);
    }

    private void levelUp(Player player) {
        int newLevel = (player.getWins() / 5) + 1;
        if (newLevel > player.getLevel()) {
            player.setLevel(newLevel);
            player.setAttackPower(player.getAttackPower() + 2);
            player.setDefensePower(player.getDefensePower() + 1);
            player.setHealth(100);
        }
    }

    @Transactional
    public void updateStatus(Player player, PlayerStatus status) {
        player.setStatus(status);
        playerRepository.save(player);
    }
}
