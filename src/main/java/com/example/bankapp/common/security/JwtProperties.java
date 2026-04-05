package com.example.bankapp.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        Long accessTokenExpirationMinutes,
        String issuer,
        String audience,
        Long clockSkewSeconds) {
}
