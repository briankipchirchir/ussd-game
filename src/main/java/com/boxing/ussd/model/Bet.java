package com.boxing.ussd.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String phoneNumber;
    private int boxNumber;
    private int amount;
    private int odds;

    @Enumerated(EnumType.STRING)
    private BetStatus status;

    private boolean won;
    private int payout;

    private LocalDateTime placedAt;

    @PrePersist
    public void onCreate() {
        placedAt = LocalDateTime.now();
        if (status == null) status = BetStatus.PENDING;
    }
}
