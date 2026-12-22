package kz.cardgamehub.controller;

import jakarta.validation.Valid;
import kz.cardgamehub.dto.AuthResponseDTO;
import kz.cardgamehub.dto.LoginDTO;
import kz.cardgamehub.dto.RegisterUserDTO;
import kz.cardgamehub.dto.UserDTO;
import kz.cardgamehub.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService){
        this.userService = userService;
    }
    @PostMapping("/api/users/register")
    public UserDTO registerUser(@Valid @RequestBody RegisterUserDTO registerUserDTO) { return userService.registerUser(registerUserDTO); }

    @PostMapping("/api/users/login")
    public AuthResponseDTO loginUser(@Valid @RequestBody LoginDTO loginDTO) { return userService.loginUser(loginDTO); }
}
