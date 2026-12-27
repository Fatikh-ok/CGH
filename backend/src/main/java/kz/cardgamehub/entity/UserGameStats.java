package kz.cardgamehub.entity;

import jakarta.persistence.*;

@Entity
@Table(name="user_game_stats", uniqueConstraints = { @UniqueConstraint(columnNames = {"user_id", "game_id"})})
public class UserGameStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;
    private Integer wins = 0;

    public UserGameStats(){

    }

    public UserGameStats(User user, Game game, Integer wins){
        this.user = user;
        this.game = game;
        this.wins = wins;
    }

    //getters
    public Integer getId() { return id; }
    public User getUser() { return user; }
    public Game getGame() { return game; }
    public Integer getWins() { return wins; }

    //setters
    public void setId(Integer id) { this.id = id; }
    public void setUser(User user) { this.user = user; }
    public void setGame(Game game) { this.game = game; }
    public void setWins(Integer wins) { this.wins = wins; }
}
