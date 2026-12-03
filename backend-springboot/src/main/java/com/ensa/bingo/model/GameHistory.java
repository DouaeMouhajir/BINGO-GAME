package com.ensa.bingo.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_histories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GameHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String gameCode;

    private String mode;
    private String winnerEmail;
    private String winnerName;
    private int totalNumbersDrawn;
    private int playerCount;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
}
