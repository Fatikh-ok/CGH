package kz.cardgamehub.repository;

import kz.cardgamehub.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GameRepository extends JpaRepository<Game, Integer> {
    List<Game> findByLanguage(String language);
}
