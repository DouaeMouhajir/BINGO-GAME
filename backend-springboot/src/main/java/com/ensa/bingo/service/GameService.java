package com.ensa.bingo.service;

import com.ensa.bingo.dto.GameEventMessage;
import com.ensa.bingo.model.ActiveGameSession;
import com.ensa.bingo.model.GameHistory;
import com.ensa.bingo.repository.GameHistoryRepository;
import com.ensa.bingo.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class GameService {

    private final SimpMessagingTemplate messagingTemplate;
    private final PlayerRepository playerRepository;
    private final GameHistoryRepository gameHistoryRepository;

    private final Map<String, ActiveGameSession> activeGames = new ConcurrentHashMap<>();
    private static final String AI_EMAIL = "ai-bot@bingo.local";
    private long tickCounter = 0;

    public ActiveGameSession createGame(String hostEmail, String hostName, String mode) {
        String code = generateRoomCode();
        ActiveGameSession session = new ActiveGameSession(code, hostEmail, hostName, mode);
        if (mode != null && mode.startsWith("AI")) {
            session.addPlayer(AI_EMAIL, "AI_FAST".equals(mode) ? "Machine Rapide (Bot)" : "Machine (Bot)");
        }
        activeGames.put(code, session);
        return session;
    }

    public ActiveGameSession joinGame(String gameCode, String playerEmail, String playerName) {
        ActiveGameSession session = getSessionOrThrow(gameCode);
        if (!"WAITING".equals(session.getStatus())) {
            throw new IllegalStateException("La partie a déjà commencé ou est terminée.");
        }
        session.addPlayer(playerEmail, playerName);
        broadcast(gameCode, GameEventMessage.builder()
                .type("PLAYER_JOINED")
                .gameCode(gameCode)
                .actorEmail(playerEmail)
                .actorName(playerName)
                .message(playerName + " a rejoint la salle !")
                .payload(session.getPlayerNames())
                .build());
        return session;
    }

    public void startGame(String gameCode, String requesterEmail) {
        ActiveGameSession session = getSessionOrThrow(gameCode);
        if (!session.getHostEmail().equals(requesterEmail)) {
            throw new IllegalStateException("Seul l'hôte peut démarrer la partie.");
        }
        session.setStatus("IN_PROGRESS");
        session.setStartedAt(LocalDateTime.now());
        String intervalMsg = "AI_FAST".equals(session.getMode()) ? "2 secondes" : "4 secondes";
        broadcast(gameCode, GameEventMessage.builder()
                .type("GAME_STARTED")
                .gameCode(gameCode)
                .message("La partie commence ! Tirage automatique toutes les " + intervalMsg + ".")
                .build());
    }

    @Scheduled(fixedRate = 2000)
    public void autoDrawNumbers() {
        tickCounter++;
        for (ActiveGameSession session : activeGames.values()) {
            if ("IN_PROGRESS".equals(session.getStatus())) {
                boolean isFastMode = "AI_FAST".equals(session.getMode());
                if (isFastMode || tickCounter % 2 == 0) {
                    drawNextNumber(session.getGameCode());
                }
            }
        }
    }

    public synchronized Integer drawNextNumber(String gameCode) {
        ActiveGameSession session = getSessionOrThrow(gameCode);
        if (!"IN_PROGRESS".equals(session.getStatus())) {
            return null;
        }

        if (session.getRemainingPool().isEmpty()) {
            finishGameWithoutWinner(session);
            return null;
        }

        int drawn = session.getRemainingPool().remove(0);
        session.getDrawnNumbers().add(drawn);

        broadcast(gameCode, GameEventMessage.builder()
                .type("NUMBER_DRAWN")
                .gameCode(gameCode)
                .drawnNumber(drawn)
                .message("Numéro tiré : " + formatBingoNumber(drawn))
                .payload(session.getDrawnNumbers())
                .build());

        if (session.getPlayerCards().containsKey(AI_EMAIL)) {
            processAiTurn(session, drawn);
        }
        return drawn;
    }

    private void processAiTurn(ActiveGameSession session, int drawnNumber) {
        int[][] aiCard = session.getPlayerCards().get(AI_EMAIL);
        boolean[][] aiMarked = session.getMarkedCells().get(AI_EMAIL);
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                if (aiCard[r][c] == drawnNumber) {
                    aiMarked[r][c] = true;
                }
            }
        }
        if (checkWinningPattern(aiMarked)) {
            declareBingo(session.getGameCode(), AI_EMAIL);
        }
    }

    public boolean markCell(String gameCode, String playerEmail, int row, int col) {
        ActiveGameSession session = getSessionOrThrow(gameCode);
        int[][] card = session.getPlayerCards().get(playerEmail);
        boolean[][] marked = session.getMarkedCells().get(playerEmail);
        if (card == null || marked == null) {
            throw new IllegalArgumentException("Joueur non inscrit dans cette partie.");
        }
        int cellValue = card[row][col];
        if (cellValue != 0 && !session.getDrawnNumbers().contains(cellValue)) {
            throw new IllegalStateException("Anti-triche : Le numéro " + cellValue + " n'a pas encore été tiré !");
        }
        marked[row][col] = true;
        return true;
    }

    public synchronized boolean declareBingo(String gameCode, String playerEmail) {
        ActiveGameSession session = getSessionOrThrow(gameCode);
        if (!"IN_PROGRESS".equals(session.getStatus())) {
            return false;
        }

        Long penaltyEnd = session.getPenaltyUntil().get(playerEmail);
        if (penaltyEnd != null && System.currentTimeMillis() < penaltyEnd) {
            throw new IllegalStateException("Pénalité active suite à un Faux Bingo. Patientez quelques secondes.");
        }

        boolean[][] marked = session.getMarkedCells().get(playerEmail);
        if (marked != null && checkWinningPattern(marked)) {
            session.setStatus("FINISHED");
            session.setWinnerEmail(playerEmail);
            session.setWinnerName(session.getPlayerNames().get(playerEmail));

            persistGameResults(session);

            broadcast(gameCode, GameEventMessage.builder()
                    .type("BINGO_WINNER")
                    .gameCode(gameCode)
                    .actorEmail(playerEmail)
                    .actorName(session.getWinnerName())
                    .message("BINGO ! " + session.getWinnerName() + " remporte la partie !")
                    .build());
            return true;
        } else {
            session.getPenaltyUntil().put(playerEmail, System.currentTimeMillis() + 5000);
            broadcast(gameCode, GameEventMessage.builder()
                    .type("FALSE_BINGO")
                    .gameCode(gameCode)
                    .actorEmail(playerEmail)
                    .actorName(session.getWinnerName() != null ? session.getWinnerName() : session.getPlayerNames().get(playerEmail))
                    .message("Faux Bingo de " + session.getPlayerNames().get(playerEmail) + " ! Pénalité de 5s.")
                    .build());
            return false;
        }
    }

    private boolean checkWinningPattern(boolean[][] m) {
        for (int i = 0; i < 5; i++) {
            if (m[i][0] && m[i][1] && m[i][2] && m[i][3] && m[i][4]) return true;
            if (m[0][i] && m[1][i] && m[2][i] && m[3][i] && m[4][i]) return true;
        }
        if (m[0][0] && m[1][1] && m[2][2] && m[3][3] && m[4][4]) return true;
        if (m[0][4] && m[1][3] && m[2][2] && m[3][1] && m[4][0]) return true;
        return false;
    }

    private void persistGameResults(ActiveGameSession session) {
        gameHistoryRepository.save(GameHistory.builder()
                .gameCode(session.getGameCode())
                .mode(session.getMode())
                .winnerEmail(session.getWinnerEmail())
                .winnerName(session.getWinnerName())
                .totalNumbersDrawn(session.getDrawnNumbers().size())
                .playerCount(session.getPlayerNames().size())
                .startedAt(session.getStartedAt())
                .endedAt(LocalDateTime.now())
                .build());

        for (String email : session.getPlayerNames().keySet()) {
            if (AI_EMAIL.equals(email)) continue;
            playerRepository.findByEmail(email).ifPresent(p -> {
                p.setGamesPlayed(p.getGamesPlayed() + 1);
                if (email.equals(session.getWinnerEmail())) {
                    p.setWins(p.getWins() + 1);
                } else {
                    p.setLosses(p.getLosses() + 1);
                }
                playerRepository.save(p);
            });
        }
    }

    private void finishGameWithoutWinner(ActiveGameSession session) {
        session.setStatus("FINISHED");
        session.setWinnerName("Aucun (75 boules tirées)");
        persistGameResults(session);
    }

    public ActiveGameSession getSessionOrThrow(String gameCode) {
        ActiveGameSession session = activeGames.get(gameCode.toUpperCase());
        if (session == null) {
            throw new IllegalArgumentException("Code de salle introuvable : " + gameCode);
        }
        return session;
    }

    private void broadcast(String gameCode, GameEventMessage msg) {
        messagingTemplate.convertAndSend("/topic/game/" + gameCode, msg);
    }

    private String generateRoomCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        Random r = new Random();
        for (int i = 0; i < 6; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }

    private String formatBingoNumber(int n) {
        if (n <= 15) return "B-" + n;
        if (n <= 30) return "I-" + n;
        if (n <= 45) return "N-" + n;
        if (n <= 60) return "G-" + n;
        return "O-" + n;
    }

    public List<Map<String, Object>> getActiveRoomsSummary() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ActiveGameSession s : activeGames.values()) {
            if (!"FINISHED".equals(s.getStatus())) {
                Map<String, Object> room = new LinkedHashMap<>();
                room.put("gameCode", s.getGameCode());
                room.put("mode", s.getMode());
                room.put("status", s.getStatus());
                room.put("players", s.getPlayerNames().values());
                room.put("drawnCount", s.getDrawnNumbers().size());
                list.add(room);
            }
        }
        return list;
    }
}
