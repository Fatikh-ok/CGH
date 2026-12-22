package kz.cardgamehub;

import kz.cardgamehub.entity.Game;
import kz.cardgamehub.repository.GameRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final GameRepository gameRepository;
    public DataInitializer(GameRepository gameRepository){
        this.gameRepository = gameRepository;
    }

    @Override
    public void run(String... args){
        if(gameRepository.count() == 0){
            gameRepository.save(new Game("Durak", "Python", "Cards"));
            gameRepository.save(new Game("Blackjack", "Python", "Cards"));
            gameRepository.save(new Game("Poker", "Python", "Cards"));
        }
    }
}
