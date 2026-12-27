package kz.cardgamehub;

import kz.cardgamehub.entity.Game;
import kz.cardgamehub.repository.GameRepository;
import kz.cardgamehub.service.AchievementService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final GameRepository gameRepository;
    private final AchievementService achievementService;
    public DataInitializer(GameRepository gameRepository, AchievementService achievementService){
        this.gameRepository = gameRepository;
        this.achievementService = achievementService;
    }

    @Override
    public void run(String... args){
        List<Game> games = gameRepository.findAll();
        for(Game i : games){
            achievementService.createDefaultAchievementForGame(i);
        }
        achievementService.createGlobalAchievement();
    }
}
