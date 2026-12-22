package kz.cardgamehub.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateGameDTO {
    @NotBlank
    private String name;
    @NotBlank
    private String language;
    @NotBlank
    private String genre;

    public CreateGameDTO(){

    }

    public CreateGameDTO(String name, String language,String genre){
        this.name = name;
        this.language = language;
        this.genre = genre;
    }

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
