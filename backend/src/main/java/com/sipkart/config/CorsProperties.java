package com.sipkart.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sipkart.cors")
public record CorsProperties(
        List<String> allowedOrigins
) {
}
