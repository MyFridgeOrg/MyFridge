package com.ai_image_processing.inventory.internal;

import com.ai_image_processing.snapshot.SnapshotAnalyzedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SnapshotAnalyzedListener {

    private final FridgeItemService fridgeItemService;

    @ApplicationModuleListener
    public void onSnapshotAnalyzed(SnapshotAnalyzedEvent event) {
        fridgeItemService.createFridgeItems(event.items());
    }


}
