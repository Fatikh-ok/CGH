package kz.cardgamehub.dto;

import java.time.LocalDateTime;

public class AchievementDTO {

    private Integer id;
    private String name;
    private String description;
    private boolean unlocked;
    private LocalDateTime unlockedAt;

    public AchievementDTO(Integer id, String name, String description, boolean unlocked, LocalDateTime unlockedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.unlocked = unlocked;
        this.unlockedAt = unlockedAt;
    }

    //getters
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isUnlocked() { return unlocked; }
    public LocalDateTime getUnlockedAt() { return unlockedAt; }
}