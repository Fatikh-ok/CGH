package kz.cardgamehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class GameResultDTO {
    @NotNull
    @Positive
    private Integer userId;
    @NotBlank
    private String game;
    @NotBlank
    private String sessionId;
    @NotNull
    @PositiveOrZero
    private Integer wins;

    public GameResultDTO(Integer userId, String game, String sessionId, Integer wins){
        this.userId = userId;
        this.game = game;
        this.sessionId = sessionId;
        this.wins = wins;
    }

    public GameResultDTO(){

    }

    //getters
    public Integer getUserId() { return userId; }
    public String getGame() { return game; }
    public String getSessionId() { return sessionId; }
    public Integer getWins() { return wins; }

    //setters
    public void setUserId(Integer userId) { this.userId = userId; }
    public void setGame(String game) { this.game = game; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public void setWins(Integer wins) { this.wins = wins; }
}
