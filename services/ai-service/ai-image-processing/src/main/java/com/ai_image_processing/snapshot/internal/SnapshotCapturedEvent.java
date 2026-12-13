package com.ai_image_processing.snapshot.internal;

public record SnapshotCapturedEvent(
        String storageKey,
        String fridgeUnitId,
        String capturedAt,
        String contentType
) {}
