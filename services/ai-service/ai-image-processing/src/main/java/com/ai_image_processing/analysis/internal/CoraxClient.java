package com.ai_image_processing.analysis.internal;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Component
public class CoraxClient {

    private final RestClient restClient;
    private final CoraxProperties properties;

    public CoraxClient(RestClient coraxRestClient, CoraxProperties properties) {
        this.restClient = coraxRestClient;
        this.properties = properties;
    }

    public JsonNode execute(byte[] image, String contentType) {
        String dataUrl = "data:" + contentType + ";base64," + Base64.getEncoder().encodeToString(image);
        var body = Map.of("payload", Map.of(
                "variables", Map.of(),
                "blobs", List.of(dataUrl)));

        Execution execution = restClient.post()
                .uri("/v1/capabilities/{capabilityId}/executions", properties.capabilityId())
                .body(body)
                .retrieve()
                .body(Execution.class);

        Instant deadline = Instant.now().plus(properties.timeout());
        while (execution != null && execution.isPending()) {
            if (Instant.now().isAfter(deadline)) {
                throw new CoraxException("Corax execution " + execution.id() + " timed out after " + properties.timeout());
            }
            sleep();
            execution = restClient.get()
                    .uri("/v1/capabilities/{capabilityId}/executions/{executionId}",
                            properties.capabilityId(), execution.id())
                    .retrieve()
                    .body(Execution.class);
        }

        if (execution == null || !"success".equals(execution.status())) {
            throw new CoraxException("Corax execution failed: " + (execution == null ? "no response" : execution.id() + " " + execution.status()));
        }
        return execution.result();
    }

    private void sleep() {
        try {
            Thread.sleep(properties.pollInterval());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CoraxException("Interrupted while waiting for Corax execution", e);
        }
    }

    record Execution(String id, String status, JsonNode result) {
        boolean isPending() {
            return "pending".equals(status) || "running".equals(status);
        }
    }

    public static class CoraxException extends RuntimeException {
        CoraxException(String message) {
            super(message);
        }

        CoraxException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
