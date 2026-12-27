package kz.cardgamehub.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "achievements")
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String description;
    @ManyToOne
    @JoinColumn(name = "game_id", nullable = true)
    private Game game;

    public Achievement(){

    }

    public Achievement(String name, String description, Game game){
        this.name = name;
        this.description = description;
        this.game = game;
    }

    //getters
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Game getGame() { return game; }

    //setters
    public void setId(Integer id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setGame(Game game) { this.game = game; }
}
