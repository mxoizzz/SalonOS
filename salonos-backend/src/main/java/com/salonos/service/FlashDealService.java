package com.salonos.service;

import com.salonos.config.CurrentUser;
import com.salonos.domain.FlashDeal;
import com.salonos.domain.Salon;
import com.salonos.domain.ServiceItem;
import com.salonos.domain.Slot;
import com.salonos.domain.enums.FlashDealStatus;
import com.salonos.dto.FlashDealDtos.CreateFlashDealRequest;
import com.salonos.dto.FlashDealDtos.FlashDealResponse;
import com.salonos.mapper.FlashDealMapper;
import com.salonos.repository.FlashDealRepository;
import com.salonos.repository.ServiceItemRepository;
import com.salonos.repository.SlotRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlashDealService {
    private final FlashDealRepository flashDealRepository;
    private final ServiceItemRepository serviceRepository;
    private final SlotRepository slotRepository;
    private final SalonService salonService;
    private final FlashDealMapper mapper;

    public FlashDealService(FlashDealRepository flashDealRepository, ServiceItemRepository serviceRepository,
            SlotRepository slotRepository, SalonService salonService, FlashDealMapper mapper) {
        this.flashDealRepository = flashDealRepository;
        this.serviceRepository = serviceRepository;
        this.slotRepository = slotRepository;
        this.salonService = salonService;
        this.mapper = mapper;
    }

    public List<FlashDealResponse> nearby() {
        return flashDealRepository.findByStatusOrderByExpiresAtAsc(FlashDealStatus.ACTIVE).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public FlashDealResponse create(CurrentUser currentUser, CreateFlashDealRequest request) {
        Salon salon = salonService.findSalon(request.salonId());
        if (!salon.getOwner().getId().equals(currentUser.id())) {
            throw new ForbiddenException("Only the salon owner can create flash deals");
        }
        Slot slot = slotRepository.findById(request.slotId()).orElseThrow(() -> new NotFoundException("Slot not found"));
        if (Boolean.TRUE.equals(slot.getBooked())) {
            throw new IllegalStateException("Cannot create a deal for a booked slot");
        }
        flashDealRepository.findBySlotIdAndStatus(slot.getId(), FlashDealStatus.ACTIVE).ifPresent(existing -> {
            throw new IllegalStateException("This slot already has an active deal");
        });
        ServiceItem service = serviceRepository.findById(request.serviceId())
                .orElseThrow(() -> new NotFoundException("Service not found"));

        int discount = Math.max(10, Math.min(50, request.discountPercent()));
        BigDecimal discountAmount = service.getPrice()
                .multiply(BigDecimal.valueOf(discount))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        FlashDeal deal = new FlashDeal();
        deal.setSalon(salon);
        deal.setSlot(slot);
        deal.setService(service);
        deal.setDiscountPercent(discount);
        deal.setOriginalPrice(service.getPrice());
        deal.setDealPrice(service.getPrice().subtract(discountAmount));
        deal.setExpiresAt(slot.getStartsAt());
        return mapper.toResponse(flashDealRepository.save(deal));
    }

    public List<FlashDealResponse> salonDeals(CurrentUser currentUser, UUID salonId) {
        Salon salon = salonService.findSalon(salonId);
        if (!salon.getOwner().getId().equals(currentUser.id())) {
            throw new ForbiddenException("Only the salon owner can view deals");
        }
        return flashDealRepository.findBySalonIdOrderByCreatedAtDesc(salonId).stream().map(mapper::toResponse).toList();
    }
}
