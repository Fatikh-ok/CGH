package kz.cardgamehub.repository;

import kz.cardgamehub.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AchievementRepository extends JpaRepository<Achievement, Integer> {
    Optional<Achievement> findByGame_Id(Integer gameId);
    Optional<Achievement> findByName(String name);
}
