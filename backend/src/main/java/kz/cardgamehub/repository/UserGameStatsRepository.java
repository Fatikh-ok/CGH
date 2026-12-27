package kz.cardgamehub.repository;

import kz.cardgamehub.entity.UserGameStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserGameStatsRepository extends JpaRepository<UserGameStats, Integer> {
    Optional<UserGameStats> findByUser_IdAndGame_Id(Integer userId, Integer gameId);
    @Query("SELECT COALESCE(SUM(s.wins),0) FROM UserGameStats s WHERE s.user.id = :userId ")
    public Integer sumWins(@Param("userId") Integer userId);
}
