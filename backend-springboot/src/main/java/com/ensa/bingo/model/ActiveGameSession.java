package com.ensa.bingo.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Data
public class ActiveGameSession {
    private String gameCode;
    private String hostEmail;
    private String mode;
    private String status;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime startedAt;

    private List<Integer> remainingPool = new ArrayList<>();
    private List<Integer> drawnNumbers = new ArrayList<>();

    private Map<String, int[][]> playerCards = new ConcurrentHashMap<>();
    private Map<String, boolean[][]> markedCells = new ConcurrentHashMap<>();
    private Map<String, String> playerNames = new ConcurrentHashMap<>();
    private Map<String, Long> penaltyUntil = new ConcurrentHashMap<>();

    private String winnerEmail;
    private String winnerName;

    public ActiveGameSession(String gameCode, String hostEmail, String hostName, String mode) {
        this.gameCode = gameCode;
        this.hostEmail = hostEmail;
        this.mode = mode;
        this.status = "WAITING";
        for (int i = 1; i <= 75; i++) {
            remainingPool.add(i);
        }
        Collections.shuffle(remainingPool);
        addPlayer(hostEmail, hostName);
    }

    public void addPlayer(String email, String name) {
        playerNames.put(email, name);
        playerCards.put(email, generateBingoCard());
        boolean[][] marked = new boolean[5][5];
        marked[2][2] = true;
        markedCells.put(email, marked);
    }

    private int[][] generateBingoCard() {
        int[][] card = new int[5][5];
        Random rand = new Random();
        for (int col = 0; col < 5; col++) {
            int min = col * 15 + 1;
            List<Integer> colNums = new ArrayList<>();
            for (int n = min; n < min + 15; n++) colNums.add(n);
            Collections.shuffle(colNums, rand);
            for (int row = 0; row < 5; row++) {
                card[row][col] = (row == 2 && col == 2) ? 0 : colNums.get(row);
            }
        }
        return card;
    }
}
