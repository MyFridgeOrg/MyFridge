package com.ai_image_processing.inventory.internal;

import com.ai_image_processing.analysis.FridgeItemDTO;

public class FridgeItemMapper {

    private FridgeItemMapper(){}

    public static FridgeItemEntity toEntity(FridgeItemDTO dto){
        FridgeItemEntity entity = new FridgeItemEntity();
        entity.setName(dto.name());
        entity.setQuantity(dto.quantity());
        entity.setExpirationDate(dto.expirationDate());
        return entity;
    }
}
