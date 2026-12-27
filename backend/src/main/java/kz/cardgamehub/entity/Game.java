package kz.cardgamehub.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "games")
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, unique = true)
    private String code;
    @Column(nullable = false)
    private String name;
    private String description;
    @Column(nullable = false)
    private Boolean enabled;

    public Game(){

    }

    public Game(String code, String name, String description, Boolean enabled){
        this.name = name;
        this.description = description;
        this.code = code;
        this.enabled = enabled;
    }

    //getters
    public Integer getId(){ return id; }
    public String getCode(){ return code; }
    public String getName(){ return name; }
    public String getDescription(){ return description; }
    public Boolean getEnabled() { return enabled; }

    //setters
    public void setId(Integer id){ this.id=id; }
    public void setName(String name){ this.name=name;}
    public void setDescription(String description){ this.description=description; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
}
