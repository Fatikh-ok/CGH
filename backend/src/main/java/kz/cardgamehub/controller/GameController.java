package kz.cardgamehub.controller;

import jakarta.validation.Valid;
import kz.cardgamehub.dto.CreateGameDTO;
import kz.cardgamehub.dto.UpdateGameDTO;
import org.springframework.web.bind.annotation.*;
import kz.cardgamehub.dto.GameDTO;
import kz.cardgamehub.service.GameService;

import java.util.List;



@RestController
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService){
        this.gameService = gameService;
    }

    @GetMapping("/api/games")
    public List<GameDTO> getGames(){
        return gameService.getGames();
    }

    @GetMapping("/api/games/{id}")
    public GameDTO getGameById(@PathVariable Integer id){
        return gameService.getGame(id);
    }

    @PostMapping("/api/games")
    public GameDTO createGame(@Valid @RequestBody CreateGameDTO gameDTO){
        return gameService.postGame(gameDTO);
    }

    @PutMapping("/api/games/{id}")
    public GameDTO putGameById(@Valid @RequestBody UpdateGameDTO gameDTO,@PathVariable Integer id) { return gameService.putGame(gameDTO, id); }

    @DeleteMapping("/api/games/{id}")
    public void deleteGameById(@PathVariable Integer id) { gameService.deleteGame(id);}
}
