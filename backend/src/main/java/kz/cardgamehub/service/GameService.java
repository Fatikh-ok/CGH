package kz.cardgamehub.service;

import kz.cardgamehub.dto.CreateGameDTO;
import kz.cardgamehub.dto.GameDTO;
import kz.cardgamehub.repository.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import kz.cardgamehub.entity.Game;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository){
        this.gameRepository = gameRepository;
    }
    public List<GameDTO> getGames() {

        List<Game> games = gameRepository.findAll();
        List<GameDTO> gamesDto = new ArrayList<>();
        for(Game game: games){
            gamesDto.add(new GameDTO(game.getId(), game.getName(), game.getLanguage(), game.getGenre()));
        }

        return gamesDto;

    }

    public GameDTO getGame(Integer id){
        Game game = gameRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Game not found"));
        GameDTO gameDto = new GameDTO(game.getId(), game.getName(), game.getLanguage(), game.getGenre());
        return gameDto;
    }

    public GameDTO postGame(CreateGameDTO gameDTO){
        Game game = new Game(gameDTO.getName(),gameDTO.getLanguage(),gameDTO.getGenre());
        Game savedGame = gameRepository.save(game);
        return new GameDTO(savedGame.getId(), savedGame.getName(), savedGame.getLanguage(), savedGame.getGenre());
    }

    public GameDTO putGame(CreateGameDTO gameDTO, Integer id){
        Game game = gameRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Game not found"));
        game.setName(gameDTO.getName());
        game.setLanguage(gameDTO.getLanguage());
        game.setGenre(gameDTO.getGenre());
        gameRepository.save(game);
        return new GameDTO(game.getId(), game.getName(), game.getLanguage(), game.getGenre());
    }

    public void deleteGame(Integer id){
        Game game = gameRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Game not found"));
        gameRepository.delete(game);
    }

}
