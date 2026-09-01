package io.github.luizfernandofonseca.igadvocacia.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, long expireDays, long expireHours, long expireMinutes) {
}
