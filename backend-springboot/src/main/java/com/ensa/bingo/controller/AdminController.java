package com.ensa.bingo.controller;

import com.ensa.bingo.model.GameHistory;
import com.ensa.bingo.repository.GameHistoryRepository;
import com.ensa.bingo.repository.PlayerRepository;
import com.ensa.bingo.service.GameService;
import com.ensa.bingo.service.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final PlayerRepository playerRepository;
    private final GameHistoryRepository gameHistoryRepository;
    private final GameService gameService;
    private final PlayerService playerService;

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboardStats() {
        List<GameHistory> histories = gameHistoryRepository.findAllByOrderByEndedAtDesc();
        List<Map<String, Object>> playerConnections = playerService.getAllPlayersConnectionStats();

        long onlineCount = playerConnections.stream()
                .filter(p -> Boolean.TRUE.equals(p.get("online")))
                .count();
        long aiGames = histories.stream()
                .filter(g -> g.getMode() != null && g.getMode().startsWith("AI"))
                .count();
        long multiGames = histories.size() - aiGames;
        double avgBalls = histories.stream()
                .mapToInt(GameHistory::getTotalNumbersDrawn)
                .average()
                .orElse(0.0);
        long totalSecondsAllPlayers = playerConnections.stream()
                .mapToLong(p -> ((Number) p.get("totalConnectedSeconds")).longValue())
                .sum();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("connectedPlayersNow", onlineCount);
        stats.put("totalPlayers", playerConnections.size());
        stats.put("totalGames", histories.size());
        stats.put("multiplayerGames", multiGames);
        stats.put("aiGames", aiGames);
        stats.put("averageBallsDrawn", Math.round(avgBalls * 10.0) / 10.0);
        stats.put("totalPlatformTimeFormatted", PlayerService.formatDuration(totalSecondsAllPlayers));
        stats.put("playerConnections", playerConnections);
        stats.put("activeRooms", gameService.getActiveRoomsSummary());
        stats.put("leaderboard", playerRepository.findTop10ByOrderByWinsDesc());
        stats.put("recentGames", histories);
        return stats;
    }

    @GetMapping("/export/csv")
    public ResponseEntity<String> exportGamesCsv() {
        List<GameHistory> histories = gameHistoryRepository.findAllByOrderByEndedAtDesc();
        StringBuilder csv = new StringBuilder("CodePartie,Mode,Gagnant,BoulesTirees,Joueurs,DateFin\n");
        for (GameHistory g : histories) {
            csv.append(String.format("%s,%s,%s,%d,%d,%s\n",
                    g.getGameCode(), g.getMode(), g.getWinnerName(),
                    g.getTotalNumbersDrawn(), g.getPlayerCount(), g.getEndedAt()));
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bingo_statistiques.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv.toString());
    }
}
