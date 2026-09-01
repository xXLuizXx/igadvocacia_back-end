package io.github.luizfernandofonseca.igadvocacia.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtUtils {
    public static final String JWT_BEARER = "Bearer ";
    public static final String JWT_AUTHORIZATION = "Authorization";

    private final JwtProperties jwtProperties;

    private SecretKey genereteKey(){
        return Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    private Date toExpireDate(Date startDateTime){
        LocalDateTime initDateTime = startDateTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime endDateTime = initDateTime.plusDays(jwtProperties.expireDays())
                .plusHours(jwtProperties.expireHours())
                .plusMinutes(jwtProperties.expireMinutes());

        return Date.from(endDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public JwtToken createToken(String email, String role){
        Date now = new Date();
        Date expireDate = toExpireDate(now);

        String token = Jwts.builder()
                .header().empty().add("typ", "JWT").add("role", role)
                .and()
                .subject(email)
                .issuedAt(now)
                .expiration(expireDate)
                .signWith(genereteKey())
                .compact();

        return new JwtToken(token);
    }

    private Claims getToken(String token){
        try {
            return Jwts.parser()
                    .verifyWith(genereteKey())
                    .build()
                    .parseSignedClaims(refactorToken(token))
                    .getPayload();
        } catch (JwtException ex) {
            log.error(String.format("Token invalido {}",ex.getMessage()));
        }
        return null;
    }

    public String getUserFromToken(String token){
        return getToken(token).getSubject();
    }

    public Boolean tokenIsValid(String token){
        try {
            Jwts.parser()
                    .verifyWith(genereteKey())
                    .build()
                    .parseSignedClaims(refactorToken(token));

            return true;
        } catch (JwtException ex) {
            log.error(String.format("Token invalido %s", ex.getMessage()));
        }
        return false;
    }

    private String refactorToken(String token){
        if(token.contains(JWT_BEARER)){
            return token.substring(JWT_BEARER.length());
        }

        return token;
    }
}
