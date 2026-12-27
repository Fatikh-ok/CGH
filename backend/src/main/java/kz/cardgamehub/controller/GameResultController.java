package kz.cardgamehub.controller;

import jakarta.validation.Valid;
import kz.cardgamehub.dto.GameResultDTO;
import kz.cardgamehub.service.UserGameStatsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

@RestController
public class GameResultController {
    @Value("${service.key}")
    private String serviceKey;
    private final UserGameStatsService userGameStatsService;
    public GameResultController(UserGameStatsService userGameStatsService){
        this.userGameStatsService = userGameStatsService;
    }
    @PostMapping("/api/game-results")
    public void receiveGameResult(@Valid @RequestBody GameResultDTO gameResultDTO, @RequestHeader(value = "X-Service-Key", required = false) String receivedKey){
        if (receivedKey == null ||
                !MessageDigest.isEqual(serviceKey.getBytes(StandardCharsets.UTF_8), receivedKey.getBytes(StandardCharsets.UTF_8)))
        {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid service key"
            );
        }
        userGameStatsService.processResult(gameResultDTO.getUserId(),gameResultDTO.getGame(),gameResultDTO.getSessionId(),gameResultDTO.getWins());
    }

}
