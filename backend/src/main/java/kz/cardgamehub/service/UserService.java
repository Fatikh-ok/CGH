package kz.cardgamehub.service;

import kz.cardgamehub.dto.AuthResponseDTO;
import kz.cardgamehub.dto.LoginDTO;
import kz.cardgamehub.dto.RegisterUserDTO;
import kz.cardgamehub.dto.UserDTO;
import kz.cardgamehub.entity.User;
import kz.cardgamehub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UserDTO registerUser(RegisterUserDTO userDTO){
        if(userRepository.existsByUsername(userDTO.getUsername())){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Username already exists");
        }

        if(userRepository.existsByEmail(userDTO.getEmail())){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
        }
        String encodedPassword = passwordEncoder.encode(userDTO.getPassword());

        User user = new User(userDTO.getUsername(),userDTO.getEmail(),encodedPassword, "USER");
        User savedUser = userRepository.save(user);
        return new UserDTO(savedUser.getId(),savedUser.getUsername(),savedUser.getEmail());
    }

    public AuthResponseDTO loginUser(LoginDTO loginDTO){
        User user = userRepository.findByEmail(loginDTO.getEmail()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Incorrect password or email"));
        if(!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Incorrect password or email");
        }
        UserDTO userdto = new UserDTO(user.getId(),user.getUsername(),user.getEmail());
        String token = jwtService.generateToken(user);
        return new AuthResponseDTO(token,"Bearer",userdto);
    }
}
