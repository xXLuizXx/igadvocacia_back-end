package com.example.igadvocacia.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Slf4j
@Component
public class JwtUtils {
    public static final String JWT_BEARER = "Bearer ";
    public static final String JWT_AUTHORIZATION = "Authorization";

    private static String secretKey;
    private static long expireDays;
    private static long expireHours;
    private static long expireMinutes;

    public JwtUtils(@Value("${jwt.secret}") String secretKey,
                     @Value("${jwt.expire-days}") long expireDays,
                     @Value("${jwt.expire-hours}") long expireHours,
                     @Value("${jwt.expire-minutes}") long expireMinutes) {
        JwtUtils.secretKey = secretKey;
        JwtUtils.expireDays = expireDays;
        JwtUtils.expireHours = expireHours;
        JwtUtils.expireMinutes = expireMinutes;
    }

    private static SecretKey genereteKey(){
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    private static Date toExpireDate(Date startDateTime){
        LocalDateTime initDateTime = startDateTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime endDateTime = initDateTime.plusDays(expireDays).plusHours(expireHours).plusMinutes(expireMinutes);

        return Date.from(endDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static JwtToken createToken(String email, String role){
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

    private static Claims getToken(String token){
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

    public static String getUserFromToken(String token){
        return getToken(token).getSubject();
    }

    public static Boolean tokenIsValid(String token){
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

    private static String refactorToken(String token){
        if(token.contains(JWT_BEARER)){
            return token.substring(JWT_BEARER.length());
        }

        return token;
    }
}
