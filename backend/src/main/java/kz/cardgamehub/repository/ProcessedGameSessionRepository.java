package kz.cardgamehub.repository;

import kz.cardgamehub.entity.ProcessedGameSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedGameSessionRepository extends JpaRepository<ProcessedGameSession, Integer> {
    boolean existsBySessionId(String sessionId);
}
