package com.ensa.bingo.service;

import com.ensa.bingo.dto.PlayerRegisterRequest;
import com.ensa.bingo.model.Player;
import com.ensa.bingo.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlayerService {
    private final PlayerRepository playerRepository;

    public Player registerOrLogin(PlayerRegisterRequest request) {
        LocalDateTime now = LocalDateTime.now();
        return playerRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .map(existing -> {
                    existing.setName(request.getName().trim());
                    existing.setSessionStartAt(now);
                    existing.setLastSeenAt(now);
                    return playerRepository.save(existing);
                })
                .orElseGet(() -> playerRepository.save(Player.builder()
                        .name(request.getName().trim())
                        .email(request.getEmail().toLowerCase().trim())
                        .gamesPlayed(0)
                        .wins(0)
                        .losses(0)
                        .totalConnectedSeconds(0)
                        .sessionStartAt(now)
                        .lastSeenAt(now)
                        .build()));
    }

    public Player heartbeat(String email) {
        LocalDateTime now = LocalDateTime.now();
        return playerRepository.findByEmail(email.toLowerCase().trim())
                .map(p -> {
                    if (p.getLastSeenAt() != null) {
                        long delta = Duration.between(p.getLastSeenAt(), now).getSeconds();
                        if (delta > 0 && delta <= 45) {
                            p.setTotalConnectedSeconds(p.getTotalConnectedSeconds() + delta);
                        } else if (delta > 45) {
                            p.setSessionStartAt(now);
                        }
                    } else {
                        p.setSessionStartAt(now);
                    }
                    p.setLastSeenAt(now);
                    return playerRepository.save(p);
                })
                .orElseThrow(() -> new IllegalArgumentException("Joueur introuvable : " + email));
    }

    public Player getStats(String email) {
        return playerRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Joueur introuvable : " + email));
    }

    public List<Player> getLeaderboard() {
        return playerRepository.findTop10ByOrderByWinsDesc();
    }

    public List<Map<String, Object>> getAllPlayersConnectionStats() {
        LocalDateTime now = LocalDateTime.now();
        return playerRepository.findAll().stream().map(p -> {
            boolean isOnline = p.getLastSeenAt() != null &&
                    Duration.between(p.getLastSeenAt(), now).getSeconds() <= 25;
            long currentSessionSec = 0;
            if (isOnline && p.getSessionStartAt() != null) {
                currentSessionSec = Math.max(0, Duration.between(p.getSessionStartAt(), now).getSeconds());
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", p.getName());
            m.put("email", p.getEmail());
            m.put("online", isOnline);
            m.put("currentSessionSeconds", currentSessionSec);
            m.put("currentSessionFormatted", formatDuration(currentSessionSec));
            m.put("totalConnectedSeconds", p.getTotalConnectedSeconds());
            m.put("totalConnectedFormatted", formatDuration(p.getTotalConnectedSeconds()));
            m.put("gamesPlayed", p.getGamesPlayed());
            m.put("wins", p.getWins());
            m.put("lastSeenAt", p.getLastSeenAt());
            return m;
        }).collect(Collectors.toList());
    }

    public static String formatDuration(long totalSeconds) {
        if (totalSeconds <= 0) return "0s";
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) return String.format("%dh %02dm %02ds", hours, minutes, seconds);
        if (minutes > 0) return String.format("%dm %02ds", minutes, seconds);
        return String.format("%ds", seconds);
    }
}
