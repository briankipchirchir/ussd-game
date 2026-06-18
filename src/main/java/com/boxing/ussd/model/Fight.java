package com.boxing.ussd.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fights")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "challenger_id")
    private Player challenger;

    @ManyToOne
    @JoinColumn(name = "opponent_id")
    private Player opponent;

    @ManyToOne
    @JoinColumn(name = "winner_id")
    private Player winner;

    private int rounds;
    private String fightLog;

    @Enumerated(EnumType.STRING)
    private FightStatus status;

    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    @PrePersist
    public void onCreate() {
        startedAt = LocalDateTime.now();
        if (status == null) status = FightStatus.ONGOING;
    }
}
