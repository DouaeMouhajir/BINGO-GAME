package com.ensa.bingo.dto;
import lombok.Data;

@Data
public class JoinGameRequest {
    private String gameCode;
    private String playerEmail;
    private String playerName;
}
