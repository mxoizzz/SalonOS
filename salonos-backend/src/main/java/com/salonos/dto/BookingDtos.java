package com.salonos.dto;

import com.salonos.entity.enums.AppointmentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class BookingDtos {
    private BookingDtos() {
    }

    public record CreateBookingRequest(UUID salonId, UUID serviceId, UUID stylistId, UUID slotId,
            UUID flashDealId, Integer loyaltyPointsToRedeem) {
    }

    public record RescheduleBookingRequest(UUID slotId, UUID stylistId) {
    }

    public record WalkInBookingRequest(UUID salonId, UUID serviceId, UUID stylistId, UUID customerId,
            String customerName, String customerPhone) {
    }

    public record CancelBookingRequest(String reason) {
    }

    public record BookingResponse(UUID id, UUID customerId, UUID salonId, String salonName, UUID serviceId,
            String serviceName, UUID stylistId, String stylistName, UUID slotId, Instant startsAt,
            AppointmentStatus status, BigDecimal totalAmount, BigDecimal discountApplied, Integer pointsEarned,
            Instant createdAt) {
    }
}
