package com.salonos.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class SalonDtos {
    private SalonDtos() {
    }

    public record SalonRequest(String name, String description, String address, BigDecimal latitude,
            BigDecimal longitude, String priceRange, String coverPhotoUrl) {
    }

    public record SalonSummary(UUID id, String name, String description, String address, BigDecimal latitude,
            BigDecimal longitude, BigDecimal rating, String priceRange, String coverPhotoUrl, long availableSlots) {
    }

    public record ServiceResponse(UUID id, String name, String description, BigDecimal price,
            Integer durationMinutes, String category) {
    }

    public record StaffResponse(UUID id, String name, String photoUrl, String bio, String specialties) {
    }

    public record SlotResponse(UUID id, UUID stylistId, Instant startsAt, Instant endsAt) {
    }

    public record SalonDetail(SalonSummary salon, List<ServiceResponse> services, List<StaffResponse> staff,
            List<SlotResponse> availableSlots) {
    }
}
