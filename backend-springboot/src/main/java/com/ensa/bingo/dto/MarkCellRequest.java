package com.ensa.bingo.dto;
import lombok.Data;

@Data
public class MarkCellRequest {
    private String gameCode;
    private String playerEmail;
    private int row;
    private int col;
}
