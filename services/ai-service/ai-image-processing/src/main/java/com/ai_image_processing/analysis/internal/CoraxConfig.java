package com.ai_image_processing.analysis.internal;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(CoraxProperties.class)
class CoraxConfig {

    @Bean
    RestClient coraxRestClient(RestClient.Builder builder, CoraxProperties properties) {
        return builder
                .baseUrl(properties.baseUrl())
                .defaultHeader("X-API-Key", properties.apiKey())
                .build();
    }
}
