package com.sipkart.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sipkart.jwt")
public record JwtProperties(
        String secret,
        long expirationMs,
        String issuer
) {
}
