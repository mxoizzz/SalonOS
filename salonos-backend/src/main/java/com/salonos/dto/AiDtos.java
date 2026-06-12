package com.salonos.dto;

import java.util.List;
import java.util.UUID;

public final class AiDtos {
    private AiDtos() {
    }

    public record BeautyAdvisorRequest(String imageUrl, Double latitude, Double longitude, String budgetPreference) {
    }

    public record BeautyAdvisorResponse(String faceShape, String hairType, List<String> skinConcerns,
            List<String> recommendedStyles, List<String> recommendedTreatments, String reasoning,
            List<SalonDtos.SalonSummary> matchedSalons) {
    }

    public record GrowthInsight(String title, String rationale, String suggestedAction, String priority) {
    }

    public record MarketingCopyRequest(UUID salonId, String campaignType, String audience, String offer) {
    }

    public record MarketingCopyResponse(String channel, String subject, String body) {
    }
}
