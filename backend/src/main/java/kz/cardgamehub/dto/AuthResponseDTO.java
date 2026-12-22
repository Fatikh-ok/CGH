package kz.cardgamehub.dto;

public class AuthResponseDTO {
    private String token;
    private String tokenType;
    private UserDTO user;

    public AuthResponseDTO(String token, String tokenType, UserDTO user){
        this.token = token;
        this.tokenType = tokenType;
        this.user = user;
    }

    public String getToken() { return token; }

    public String getTokenType() { return tokenType; }

    public UserDTO getUser() { return user; }
}
