package com.ai_image_processing.analysis;

import com.ai_image_processing.analysis.internal.CoraxClient;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class SnapshotAnalyzer {

    private final CoraxClient coraxClient;
    private final JsonMapper jsonMapper;

    public SnapshotAnalyzer(CoraxClient coraxClient, JsonMapper jsonMapper) {
        this.coraxClient = coraxClient;
        this.jsonMapper = jsonMapper;
    }

    public FridgeItemListDTO analyze(byte[] image, String contentType) {
        JsonNode result = coraxClient.execute(image, contentType);
        // Schema output arrives as a JSON object; text output as a string that may contain JSON.
        if (result.isString()) {
            return jsonMapper.readValue(result.asString(), FridgeItemListDTO.class);
        }
        return jsonMapper.treeToValue(result, FridgeItemListDTO.class);
    }
}
