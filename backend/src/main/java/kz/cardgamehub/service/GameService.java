package kz.cardgamehub.service;

import jakarta.transaction.Transactional;
import kz.cardgamehub.dto.CreateGameDTO;
import kz.cardgamehub.dto.GameDTO;
import kz.cardgamehub.dto.UpdateGameDTO;
import kz.cardgamehub.repository.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;

import kz.cardgamehub.entity.Game;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final AchievementService achievementService;

    public GameService(GameRepository gameRepository, AchievementService achievementService){
        this.gameRepository = gameRepository;
        this.achievementService = achievementService;
    }
    public List<GameDTO> getGames() {

        List<Game> games = gameRepository.findAll();
        List<GameDTO> gamesDto = new ArrayList<>();
        for(Game game: games){
            gamesDto.add(new GameDTO(game.getId(),game.getCode(),game.getName(),game.getDescription(),game.getEnabled()));
        }

        return gamesDto;

    }

    public GameDTO getGame(Integer id){
        Game game = gameRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Game not found"));
        GameDTO gameDto = new GameDTO(game.getId(),game.getCode(),game.getName(),game.getDescription(),game.getEnabled());
        return gameDto;
    }

    @Transactional
    public GameDTO postGame(CreateGameDTO gameDTO){
        Game game = new Game(gameDTO.getCode(),gameDTO.getName(),gameDTO.getDescription(),true);
        Game savedGame = gameRepository.save(game);
        achievementService.createDefaultAchievementForGame(savedGame);
        return new GameDTO(savedGame.getId(),savedGame.getCode(),savedGame.getName(),savedGame.getDescription(),savedGame.getEnabled());
    }
    @Transactional
    public GameDTO putGame(UpdateGameDTO gameDTO, Integer id){
        Game game = gameRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Game not found"));
        game.setName(gameDTO.getName());
        game.setDescription(gameDTO.getDescription());
        game.setEnabled(gameDTO.getEnabled());
        return new GameDTO(game.getId(), game.getCode(), game.getName(), game.getDescription(), game.getEnabled());
    }

    public void deleteGame(Integer id){
        Game game = gameRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Game not found"));
        gameRepository.delete(game);
    }

}
