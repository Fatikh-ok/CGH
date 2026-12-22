package kz.cardgamehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterUserDTO {
    @NotBlank
    private String username;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    @Size(min = 8, max = 100)
    private String password;

    public RegisterUserDTO(String username, String email, String password){
        this.username = username;
        this.email = email;
        this.password = password;
    }
    public RegisterUserDTO(){}

    public String getUsername(){ return username; }
    public String getEmail(){ return email; }
    public String getPassword(){ return password; }

}
