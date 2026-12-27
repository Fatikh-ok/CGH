package kz.cardgamehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateGameDTO {
    @NotBlank
    @Size(max = 100)
    private String name;
    @Size(max = 500)
    private String description;
    @NotNull
    private Boolean enabled;

    public UpdateGameDTO(String name, String description, Boolean enabled){
        this.name = name;
        this.description = description;
        this.enabled = enabled;
    }

    public UpdateGameDTO(){

    }

    //getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Boolean getEnabled() { return enabled; }
}
