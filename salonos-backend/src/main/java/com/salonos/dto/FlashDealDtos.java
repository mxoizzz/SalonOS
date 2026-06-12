package com.salonos.dto;

import com.salonos.entity.enums.FlashDealStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class FlashDealDtos {
    private FlashDealDtos() {
    }

    public record CreateFlashDealRequest(UUID salonId, UUID slotId, UUID serviceId, Integer discountPercent) {
    }

    public record FlashDealResponse(UUID id, UUID salonId, String salonName, UUID slotId, UUID serviceId,
            String serviceName, Integer discountPercent, BigDecimal originalPrice, BigDecimal dealPrice,
            FlashDealStatus status, Instant expiresAt) {
    }
}
