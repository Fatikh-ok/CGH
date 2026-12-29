package kz.cardgamehub.config;

import jakarta.servlet.http.HttpServletResponse;
import kz.cardgamehub.repository.UserRepository;
import kz.cardgamehub.service.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import kz.cardgamehub.security.JwtAuthenticationFilter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.Customizer;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService, UserRepository userRepository) throws Exception {
        http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable()).exceptionHandling(exception ->
                        exception.authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
                        )
                )
                .authorizeHttpRequests(auth -> {
            auth.requestMatchers("/api/users/register", "/api/users/login").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/api/games/**").permitAll();
            auth.requestMatchers(HttpMethod.POST, "/api/games/**").hasRole("ADMIN");
            auth.requestMatchers(HttpMethod.PUT, "/api/games/**").hasRole("ADMIN");
            auth.requestMatchers(HttpMethod.DELETE, "/api/games/**").hasRole("ADMIN");
            auth.requestMatchers(HttpMethod.POST, "/api/game-results").permitAll();

            auth.anyRequest().authenticated();
        });
        http.addFilterBefore(new JwtAuthenticationFilter(jwtService, userRepository), UsernamePasswordAuthenticationFilter.class).sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );
        return http.build();
    }
}
