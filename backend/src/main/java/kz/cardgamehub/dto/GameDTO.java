package kz.cardgamehub.dto;

public class GameDTO {
    private int id;
    private String name;
    private String language;
    private String genre;

    public GameDTO(int id, String name, String language,String genre){
        this.id = id;
        this.name = name;
        this.language = language;
        this.genre = genre;
    }

    public int getId(){ return id; }

    public String getName(){
        return name;
    }

    public String getLanguage(){
        return language;
    }

    public String getGenre(){
        return genre;
    }
}
