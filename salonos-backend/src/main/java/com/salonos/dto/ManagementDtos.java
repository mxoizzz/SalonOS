package com.salonos.dto;

import com.salonos.entity.enums.BeautyPassTier;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ManagementDtos {
    private ManagementDtos() {
    }

    public record ServiceRequest(String name, String description, BigDecimal price, Integer durationMinutes,
            String category, List<UUID> assignedStylistIds) {
    }

    public record ServiceManagementResponse(UUID id, UUID salonId, String name, String description, BigDecimal price,
            Integer durationMinutes, String category, List<UUID> assignedStylistIds, Boolean active) {
    }

    public record StaffRequest(String name, String photoUrl, String bio, String specialties,
            String weeklyAvailability, String timeOffNotes) {
    }

    public record StaffManagementResponse(UUID id, UUID salonId, String name, String photoUrl, String bio,
            String specialties, String weeklyAvailability, String timeOffNotes, Boolean active) {
    }

    public record SlotRequest(UUID salonId, UUID stylistId, Instant startsAt, Instant endsAt) {
    }

    public record SlotManagementResponse(UUID id, UUID salonId, UUID stylistId, Instant startsAt, Instant endsAt,
            Boolean booked, Boolean active) {
    }

    public record ReviewRequest(UUID salonId, Integer rating, String comment) {
    }

    public record ReviewResponse(UUID id, UUID salonId, UUID customerId, String customerName, Integer rating,
            String comment, Instant createdAt) {
    }

    public record SalonImageRequest(String imageUrl, String caption, Integer sortOrder) {
    }

    public record SalonImageResponse(UUID id, UUID salonId, String imageUrl, String caption, Integer sortOrder) {
    }

    public record CustomerProfile(UUID id, String email, String fullName, String phone, Integer visitCount,
            BigDecimal lifetimeSpend, Instant lastVisitAt, String segment, List<BookingDtos.BookingResponse> visits) {
    }

    public record LoyaltyResponse(UUID userId, BeautyPassTier tier, Integer loyaltyPoints, BigDecimal redeemableValue) {
    }

    public record MembershipRequest(BeautyPassTier tier) {
    }

    public record AnalyticsPoint(String label, BigDecimal revenue, long bookings) {
    }

    public record OccupancyResponse(long totalSlots, long bookedSlots, double occupancyRate) {
    }

    public record AdminPlatformSummary(long users, long salons, long bookings, BigDecimal revenue) {
    }
}
