package com.boxing.ussd.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FightResultDTO {
    private String winnerName;
    private String loserName;
    private int rounds;
    private String fightLog;
    private int coinsEarned;
}
