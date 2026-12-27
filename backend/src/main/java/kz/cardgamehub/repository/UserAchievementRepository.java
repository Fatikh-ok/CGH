package kz.cardgamehub.repository;

import kz.cardgamehub.entity.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserAchievementRepository extends JpaRepository<UserAchievement, Integer> {
    boolean existsByUser_IdAndAchievement_Id(Integer userId, Integer achievementId);
    List<UserAchievement> findByUser_Id(Integer userId);
}
