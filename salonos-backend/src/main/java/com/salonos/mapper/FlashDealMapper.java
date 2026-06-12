package com.salonos.mapper;

import com.salonos.entity.FlashDeal;
import com.salonos.dto.FlashDealDtos.FlashDealResponse;
import org.springframework.stereotype.Component;

@Component
public class FlashDealMapper {
    public FlashDealResponse toResponse(FlashDeal deal) {
        return new FlashDealResponse(
                deal.getId(),
                deal.getSalon().getId(),
                deal.getSalon().getName(),
                deal.getSlot().getId(),
                deal.getService().getId(),
                deal.getService().getName(),
                deal.getDiscountPercent(),
                deal.getOriginalPrice(),
                deal.getDealPrice(),
                deal.getStatus(),
                deal.getExpiresAt());
    }
}
