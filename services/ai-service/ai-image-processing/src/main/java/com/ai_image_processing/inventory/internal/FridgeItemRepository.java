package com.ai_image_processing.inventory.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FridgeItemRepository extends JpaRepository<FridgeItemEntity, String> {
    Optional<FridgeItemEntity> findByNameIgnoreCase(String name);
}