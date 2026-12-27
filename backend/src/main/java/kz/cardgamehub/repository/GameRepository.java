package kz.cardgamehub.repository;

import kz.cardgamehub.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Integer> {
    Optional<Game> findByCode(String code);
}
