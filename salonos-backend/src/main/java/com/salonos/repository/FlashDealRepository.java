package com.salonos.repository;

import com.salonos.entity.FlashDeal;
import com.salonos.entity.enums.FlashDealStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlashDealRepository extends JpaRepository<FlashDeal, UUID> {
    List<FlashDeal> findByStatusOrderByExpiresAtAsc(FlashDealStatus status);

    List<FlashDeal> findBySalonIdOrderByCreatedAtDesc(UUID salonId);

    Optional<FlashDeal> findBySlotIdAndStatus(UUID slotId, FlashDealStatus status);
}
