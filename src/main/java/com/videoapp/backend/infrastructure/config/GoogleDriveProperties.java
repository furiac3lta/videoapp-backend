package com.videoapp.backend.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.google-drive")
public record GoogleDriveProperties(
        boolean enabled,
        String credentialsPath
) {
}
