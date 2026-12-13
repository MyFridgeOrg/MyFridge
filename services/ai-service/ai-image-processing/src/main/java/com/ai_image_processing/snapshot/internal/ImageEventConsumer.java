package com.ai_image_processing.snapshot.internal;

import com.ai_image_processing.analysis.SnapshotAnalyzer;
import com.ai_image_processing.analysis.FridgeItemListDTO;
import com.ai_image_processing.snapshot.SnapshotAnalyzedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@RequiredArgsConstructor
class ImageEventConsumer {

    private final SnapshotStore snapshotStore;
    private final SnapshotAnalyzer snapshotAnalyzer;
    private final ApplicationEventPublisher events;
    private final TransactionTemplate tx;

    @KafkaListener(topics = "${myfridge.kafka.topic}")
    void on(SnapshotCapturedEvent message) {
        byte[] image = snapshotStore.load(message.storageKey());
        FridgeItemListDTO items = snapshotAnalyzer.analyze(image, message.contentType());
        tx.executeWithoutResult(s ->
                events.publishEvent(new SnapshotAnalyzedEvent(message.fridgeUnitId(), message.capturedAt(), items)));
    }
}
