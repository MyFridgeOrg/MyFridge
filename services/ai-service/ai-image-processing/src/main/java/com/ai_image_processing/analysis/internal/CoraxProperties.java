package com.ai_image_processing.analysis.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("myfridge.corax")
public record CoraxProperties(
        String baseUrl,
        String capabilityId,
        String apiKey,
        Duration pollInterval,
        Duration timeout
) {}
