package com.ensa.bingo.controller;

import com.ensa.bingo.dto.PlayerRegisterRequest;
import com.ensa.bingo.model.Player;
import com.ensa.bingo.service.PlayerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerController {
    private final PlayerService playerService;

    @PostMapping("/register")
    public Player register(@Valid @RequestBody PlayerRegisterRequest request) {
        return playerService.registerOrLogin(request);
    }

    @PostMapping("/{email}/heartbeat")
    public Map<String, Object> heartbeat(@PathVariable String email) {
        Player p = playerService.heartbeat(email);
        return Map.of(
                "status", "OK",
                "totalConnectedSeconds", p.getTotalConnectedSeconds(),
                "totalConnectedFormatted", PlayerService.formatDuration(p.getTotalConnectedSeconds())
        );
    }

    @GetMapping("/{email}/stats")
    public Player getStats(@PathVariable String email) {
        return playerService.getStats(email);
    }

    @GetMapping("/leaderboard")
    public List<Player> leaderboard() {
        return playerService.getLeaderboard();
    }
}
