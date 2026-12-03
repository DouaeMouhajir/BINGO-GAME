package com.ensa.bingo.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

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

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String sessionToken;

    private int gamesPlayed;
    private int wins;
    private int losses;
    private long totalConnectedSeconds;
    private LocalDateTime sessionStartAt;
    private LocalDateTime lastSeenAt;
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.sessionToken == null) {
            this.sessionToken = UUID.randomUUID().toString();
        }
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.sessionStartAt = now;
        this.lastSeenAt = now;
    }
}
