package kz.cardgamehub.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "games")
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String language;
    private String genre;

    public Game(){

    }

    public Game(String name, String language, String genre){
        this.name = name;
        this.language = language;
        this.genre = genre;
    }

    //getters
    public Integer getId(){ return id; }
    public String getName(){ return name; }
    public String getLanguage(){ return language; }
    public String getGenre(){ return genre; }

    //setters
    public void setId(Integer id){ this.id=id; }
    public void setName(String name){ this.name=name;}
    public void setLanguage(String language){ this.language=language; }
    public void setGenre(String genre){ this.genre=genre; }
}
