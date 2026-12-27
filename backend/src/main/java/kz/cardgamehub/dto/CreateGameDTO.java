package kz.cardgamehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateGameDTO {
    @NotBlank
    @Size(max = 50)
    private String code;
    @NotBlank
    @Size(max = 100)
    private String name;
    @Size(max = 500)
    private String description;

    public CreateGameDTO(){

    }

    public CreateGameDTO(String code,String name, String description){
        this.code = code;
        this.name = name;
        this.description = description;
    }
    public String getCode(){
        return code;
    }
    public String getName(){
        return name;
    }
    public String getDescription(){
        return description;
    }
}
