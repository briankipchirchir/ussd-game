package com.boxing.ussd.dto;

import com.boxing.ussd.model.Player;
import lombok.Data;

@Data
public class PlayerDTO {
    private Long id;
    private String phoneNumber;
    private String name;
    private int level;
    private int wins;
    private int losses;
    private int totalFights;
    private int coins;
    private int health;
    private int attackPower;
    private int defensePower;

    public static PlayerDTO from(Player p) {
        PlayerDTO dto = new PlayerDTO();
        dto.setId(p.getId());
        dto.setPhoneNumber(p.getPhoneNumber());
        dto.setName(p.getName());
        dto.setLevel(p.getLevel());
        dto.setWins(p.getWins());
        dto.setLosses(p.getLosses());
        dto.setTotalFights(p.getTotalFights());
        dto.setCoins(p.getCoins());
        dto.setHealth(p.getHealth());
        dto.setAttackPower(p.getAttackPower());
        dto.setDefensePower(p.getDefensePower());
        return dto;
    }
}
