package kz.cardgamehub.controller;

import kz.cardgamehub.dto.AchievementDTO;
import kz.cardgamehub.service.AchievementService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AchievementController {

    private final AchievementService achievementService;

    public AchievementController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @GetMapping("/api/achievements")
    public List<AchievementDTO> getAchievements(Authentication authentication) {
        Integer userId = (Integer) authentication.getPrincipal();
        return achievementService.getUserAchievements(userId);
    }
}