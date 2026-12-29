package kz.cardgamehub.service;

import kz.cardgamehub.entity.*;
import kz.cardgamehub.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import kz.cardgamehub.dto.AchievementDTO;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AchievementService {
    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final GameRepository gameRepository;
    private final UserRepository userRepository;
    private final UserGameStatsRepository userGameStatsRepository;
    public AchievementService(AchievementRepository achievementRepository, UserAchievementRepository userAchievementRepository, GameRepository gameRepository, UserRepository userRepository, UserGameStatsRepository userGameStatsRepository){
        this.achievementRepository = achievementRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.gameRepository = gameRepository;
        this.userRepository = userRepository;
        this.userGameStatsRepository = userGameStatsRepository;
    }
    public void createDefaultAchievementForGame(Game game){
        if(!achievementRepository.findByGame_Id(game.getId()).isEmpty()){
            return;
        }
        Achievement achievement = new Achievement("Мастер " + game.getName(), "Один раз победи в " + game.getName(), game);
        achievementRepository.save(achievement);
    }

    public void createGlobalAchievement(){
        if(achievementRepository.findByName("Карточный мастер").isEmpty()){
            Achievement achievement = new Achievement("Карточный мастер", "Победи в каждой игре хотя-бы раз", null);
            achievementRepository.save(achievement);
        }
        if(achievementRepository.findByName("Грандмастер").isEmpty()){
            Achievement achievement = new Achievement("Грандмастер", "Победи 10 раз в любой игре", null);
            achievementRepository.save(achievement);
        }
        if(achievementRepository.findByName("Легенда").isEmpty()){
            Achievement achievement = new Achievement("Легенда", "Победи 100 раз в любой игре", null);
            achievementRepository.save(achievement);
        }
    }

    public void checkGameAchievement(Integer userId, Integer gameId){
        UserGameStats userGameStats = userGameStatsRepository.findByUser_IdAndGame_Id(userId, gameId).orElse(null);
        if(userGameStats == null){ return; }
        if(userGameStats.getWins() < 1){ return; }

        Achievement achievement = achievementRepository.findByGame_Id(gameId).orElse(null);
        if(achievement == null){ return; }
        if(userAchievementRepository.existsByUser_IdAndAchievement_Id(userId, achievement.getId())){ return; }

        User user = userRepository.findById(userId).orElse(null);
        if(user == null){ return; }

        UserAchievement userAchievement = new UserAchievement(user, achievement, LocalDateTime.now());
        userAchievementRepository.save(userAchievement);
    }

    public void checkGrandmasterAchievement(Integer userId){
        Integer wins = userGameStatsRepository.sumWins(userId);
        if(wins < 10){ return; }

        Achievement achievement = achievementRepository.findByName("Грандмастер").orElse(null);
        if(achievement == null) { return; }
        if(userAchievementRepository.existsByUser_IdAndAchievement_Id(userId, achievement.getId())){ return; }

        User user = userRepository.findById(userId).orElse(null);
        if(user == null){ return; }

        UserAchievement userAchievement = new UserAchievement(user, achievement, LocalDateTime.now());
        userAchievementRepository.save(userAchievement);
    }

    public void checkLegendAchievement(Integer userId){
        Integer wins = userGameStatsRepository.sumWins(userId);
        if(wins < 100){ return; }

        Achievement achievement = achievementRepository.findByName("Легенда").orElse(null);
        if(achievement == null) { return; }
        if(userAchievementRepository.existsByUser_IdAndAchievement_Id(userId, achievement.getId())){ return; }

        User user = userRepository.findById(userId).orElse(null);
        if(user == null){ return; }

        UserAchievement userAchievement = new UserAchievement(user, achievement, LocalDateTime.now());
        userAchievementRepository.save(userAchievement);
    }

    public void checkCardMasterAchievement(Integer userId) {
        List<Game> games = gameRepository.findAll();
        for(Game game : games){
            UserGameStats userGameStats = userGameStatsRepository.findByUser_IdAndGame_Id(userId, game.getId()).orElse(null);
            if(userGameStats == null) { return; }
            if (userGameStats.getWins() < 1) { return; }
        }

        Achievement achievement = achievementRepository.findByName("Карточный мастер").orElse(null);
        if(achievement == null) { return; }
        if(userAchievementRepository.existsByUser_IdAndAchievement_Id(userId,achievement.getId())){ return; }

        User user = userRepository.findById(userId).orElse(null);
        if(user == null){ return; }

        UserAchievement userAchievement = new UserAchievement(user, achievement, LocalDateTime.now());
        userAchievementRepository.save(userAchievement);
    }

    public List<AchievementDTO> getUserAchievements(Integer userId) {

        List<Achievement> achievements = achievementRepository.findAll();
        List<UserAchievement> unlocked = userAchievementRepository.findByUser_Id(userId);
        List<AchievementDTO> result = new ArrayList<>();

        for (Achievement achievement : achievements) {
            boolean isUnlocked = false;
            LocalDateTime unlockedAt = null;
            for (UserAchievement userAchievement : unlocked) {
                if (userAchievement.getAchievement().getId().equals(achievement.getId())) {
                    isUnlocked = true;
                    unlockedAt = userAchievement.getUnlockedAt();
                    break;
                }
            }
            result.add(new AchievementDTO(
                    achievement.getId(),
                    achievement.getName(),
                    achievement.getDescription(),
                    isUnlocked,
                    unlockedAt
            ));
        }
        return result;
    }
}
