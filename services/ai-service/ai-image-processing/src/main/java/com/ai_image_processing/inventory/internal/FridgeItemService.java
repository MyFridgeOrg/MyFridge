package com.ai_image_processing.inventory.internal;

import com.ai_image_processing.analysis.FridgeItemListDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FridgeItemService {

    private final FridgeItemRepository fridgeItemRepository;

    @Transactional
    public void createFridgeItems(FridgeItemListDTO items) {
        List<FridgeItemEntity> entities = items.fridgeItems().stream()
                .map(dto -> fridgeItemRepository.findByNameIgnoreCase(dto.name())
                        .map(existing -> {
                            existing.setQuantity(dto.quantity());
                            existing.setExpirationDate(dto.expirationDate());
                            return existing;
                        })
                        .orElse(FridgeItemMapper.toEntity(dto)))
                .toList();
        fridgeItemRepository.saveAll(entities);
    }
}
