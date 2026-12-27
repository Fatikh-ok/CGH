package kz.cardgamehub.service;

import kz.cardgamehub.entity.ProcessedGameSession;
import kz.cardgamehub.repository.ProcessedGameSessionRepository;
import org.springframework.transaction.annotation.Transactional;
import kz.cardgamehub.entity.Game;
import kz.cardgamehub.entity.User;
import kz.cardgamehub.entity.UserGameStats;
import kz.cardgamehub.repository.GameRepository;
import kz.cardgamehub.repository.UserGameStatsRepository;
import kz.cardgamehub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserGameStatsService {
    private final UserGameStatsRepository userGameStatsRepository;
    private final UserRepository userRepository;
    private final GameRepository gameRepository;
    private final AchievementService achievementService;
    private final ProcessedGameSessionRepository processedGameSessionRepository;

    public UserGameStatsService(UserGameStatsRepository userGameStatsRepository, UserRepository userRepository, GameRepository gameRepository, AchievementService achievementService, ProcessedGameSessionRepository processedGameSessionRepository){
        this.userGameStatsRepository = userGameStatsRepository;
        this.userRepository = userRepository;
        this.gameRepository = gameRepository;
        this.achievementService = achievementService;
        this.processedGameSessionRepository = processedGameSessionRepository;
    }

    @Transactional
    public void processResult(Integer userId, String gameCode, String sessionId, Integer sessionWins){
        if(sessionId == null || sessionId.isBlank()){ throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid session"); }
        if(sessionWins == null || sessionWins < 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid session"); }
        if(processedGameSessionRepository.existsBySessionId(sessionId)){ return; }

        User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        Game game = gameRepository.findByCode(gameCode).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Game not found"));
        if (!game.getEnabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game is disabled");
        }
        UserGameStats userGameStats = userGameStatsRepository.findByUser_IdAndGame_Id(userId, game.getId()).orElse(null);
        if(userGameStats == null){
            userGameStats = new UserGameStats(user,game,sessionWins);
        } else{
            userGameStats.setWins(userGameStats.getWins()+sessionWins);
        }
        userGameStatsRepository.save(userGameStats);
        achievementService.checkGameAchievement(userId, game.getId());
        achievementService.checkGrandmasterAchievement(userId);
        achievementService.checkLegendAchievement(userId);
        achievementService.checkCardMasterAchievement(userId);

        ProcessedGameSession processedGameSession = new ProcessedGameSession(sessionId,user,game);
        processedGameSessionRepository.save(processedGameSession);
    }
}
