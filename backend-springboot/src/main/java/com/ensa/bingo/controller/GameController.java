package com.ensa.bingo.controller;

import com.ensa.bingo.dto.CreateGameRequest;
import com.ensa.bingo.dto.JoinGameRequest;
import com.ensa.bingo.dto.MarkCellRequest;
import com.ensa.bingo.model.ActiveGameSession;
import com.ensa.bingo.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {
    private final GameService gameService;

    @PostMapping("/create")
    public ActiveGameSession createGame(@RequestBody CreateGameRequest request) {
        return gameService.createGame(request.getHostEmail(), request.getHostName(), request.getMode());
    }

    @PostMapping("/join")
    public ActiveGameSession joinGame(@RequestBody JoinGameRequest request) {
        return gameService.joinGame(request.getGameCode(), request.getPlayerEmail(), request.getPlayerName());
    }

    @PostMapping("/{gameCode}/start")
    public Map<String, String> startGame(@PathVariable String gameCode, @RequestParam String hostEmail) {
        gameService.startGame(gameCode, hostEmail);
        return Map.of("status", "STARTED");
    }

    @PostMapping("/mark")
    public Map<String, Boolean> markCell(@RequestBody MarkCellRequest request) {
        boolean valid = gameService.markCell(request.getGameCode(), request.getPlayerEmail(), request.getRow(), request.getCol());
        return Map.of("marked", valid);
    }

    @PostMapping("/{gameCode}/bingo")
    public Map<String, Boolean> declareBingo(@PathVariable String gameCode, @RequestParam String playerEmail) {
        boolean won = gameService.declareBingo(gameCode, playerEmail);
        return Map.of("winner", won);
    }

    @GetMapping("/{gameCode}")
    public ActiveGameSession getGame(@PathVariable String gameCode) {
        return gameService.getSessionOrThrow(gameCode);
    }
}
