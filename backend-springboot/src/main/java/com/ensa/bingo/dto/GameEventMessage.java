package com.ensa.bingo.dto;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GameEventMessage {
    private String type;
    private String gameCode;
    private Integer drawnNumber;
    private String actorEmail;
    private String actorName;
    private String message;
    private Object payload;
}
