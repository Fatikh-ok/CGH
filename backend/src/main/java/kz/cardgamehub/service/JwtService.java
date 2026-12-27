package kz.cardgamehub.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;
import kz.cardgamehub.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Jwts;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;

@Service
public class JwtService {

    private final SecretKey secretKey;

    public JwtService(@Value("${jwt.secret}") String secret) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(User user){
        String token = Jwts.builder().subject(String.valueOf(user.getId())).claim("userId", user.getId()).claim("role",user.getRole()).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)).signWith(secretKey, Jwts.SIG.HS256).compact();
        return token;
    }

    public Claims extractAllClaims(String token){
        Claims claims = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
        return claims;
    }

    public Integer extractUserId(String token){
        Claims claims = extractAllClaims(token);
        return claims.get("userId",Integer.class);
    }

    public String extractUserRole(String token){
        Claims claims = extractAllClaims(token);
        return claims.get("role",String.class);
    }

    public Boolean isTokenExpired(String token){
        Claims claims = extractAllClaims(token);
        return claims.getExpiration().before(new Date());
    }
}
