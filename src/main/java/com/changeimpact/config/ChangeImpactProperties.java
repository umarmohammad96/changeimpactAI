package com.changeimpact.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "changeimpact.analysis")
public record ChangeImpactProperties(
        Path allowedBaseDir,
        int maxInputChars
) {
    public ChangeImpactProperties {
        if (allowedBaseDir == null) {
            allowedBaseDir = Path.of("./samples");
        }
        if (maxInputChars <= 0) {
            maxInputChars = 30_000;
        }
    }
}
