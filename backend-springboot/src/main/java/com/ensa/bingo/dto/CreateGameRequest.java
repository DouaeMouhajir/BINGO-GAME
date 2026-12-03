package com.ensa.bingo.dto;
import lombok.Data;

@Data
public class CreateGameRequest {
    private String hostEmail;
    private String hostName;
    private String mode;
}
