package com.ai_image_processing.analysis;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;

@Component
public class SnapshotAnalyzer {

    private final ChatClient chatClient;

    public SnapshotAnalyzer(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public FridgeItemListDTO analyze(byte[] image, String contentType) {
        try {
            return chatClient.prompt()
                    .user(userMessage -> userMessage
                            .text("List all the food items in this image")
                            .media(MimeTypeUtils.parseMimeType(contentType), new ByteArrayResource(image))
                    )
                    .call()
                    .entity(FridgeItemListDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to analyze snapshot", e);
        }
    }
}
