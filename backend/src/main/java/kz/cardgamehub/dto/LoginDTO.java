package kz.cardgamehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginDTO {
    @Email
    private String email;
    @NotBlank
    private String password;

    public LoginDTO(String email, String password){
        this.email = email;
        this.password = password;
    }

    public LoginDTO(){}

    public String getEmail() { return email; }

    public String getPassword(){ return password; }
}
