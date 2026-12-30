package com.sipkart.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sipkart.platform")
public record PlatformProperties(
        String currentPhase,
        boolean simulationMode,
        boolean realCommerceEnabled,
        long otpExpirySeconds
) {
}
