package com.ai_image_processing.snapshot;

import com.ai_image_processing.analysis.FridgeItemListDTO;

public record SnapshotAnalyzedEvent(
        String fridgeUnitId,
        String capturedAt,
        FridgeItemListDTO items
) {}
