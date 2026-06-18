package com.boxing.ussd.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "players")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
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

    @Enumerated(EnumType.STRING)
    private PlayerStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime lastActive;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        lastActive = LocalDateTime.now();
        if (level == 0) level = 1;
        if (health == 0) health = 100;
        if (attackPower == 0) attackPower = 10;
        if (defensePower == 0) defensePower = 5;
        if (status == null) status = PlayerStatus.ACTIVE;
    }

    @PreUpdate
    public void onUpdate() {
        lastActive = LocalDateTime.now();
    }
}
