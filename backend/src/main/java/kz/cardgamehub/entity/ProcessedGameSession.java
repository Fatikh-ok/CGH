package kz.cardgamehub.entity;

import jakarta.persistence.*;

@Entity
@Table(name="processed_game_session", uniqueConstraints = { @UniqueConstraint(columnNames = {"session_id"})})
public class ProcessedGameSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    private String sessionId;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    public ProcessedGameSession(){

    }

    public ProcessedGameSession(String sessionId, User user, Game game){
        this.sessionId = sessionId;
        this.user = user;
        this.game = game;
    }

    //getters
    public Integer getId() { return id; }
    public String getSessionId() { return sessionId; }
    public User getUser() { return user; }
    public Game getGame() { return game; }

    //setters
    public void setId(Integer id) { this.id = id; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public void setUser(User user) { this.user = user; }
    public void setGame(Game game) { this.game = game; }
}
