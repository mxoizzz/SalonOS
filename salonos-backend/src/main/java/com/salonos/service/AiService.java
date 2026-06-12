package com.salonos.service;

import com.salonos.dto.AiDtos.BeautyAdvisorRequest;
import com.salonos.dto.AiDtos.BeautyAdvisorResponse;
import com.salonos.dto.AiDtos.GrowthInsight;
import com.salonos.dto.AiDtos.MarketingCopyRequest;
import com.salonos.dto.AiDtos.MarketingCopyResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AiService {
    private final SalonService salonService;

    public AiService(SalonService salonService) {
        this.salonService = salonService;
    }

    public BeautyAdvisorResponse beautyAdvisor(BeautyAdvisorRequest request) {
        var salons = salonService.nearby(request.latitude(), request.longitude(), 10.0).stream().limit(5).toList();
        return new BeautyAdvisorResponse(
                "oval",
                "medium density, slightly wavy",
                List.of("mild dryness", "uneven tone"),
                List.of("soft layers", "face-framing curtain fringe", "textured blowout"),
                List.of("hydrating facial", "scalp spa", "gloss treatment"),
                "Demo response: matched recommendations to versatile salon services and near-term availability.",
                salons);
    }

    public List<GrowthInsight> growthInsights(UUID salonId) {
        return List.of(
                new GrowthInsight("Low occupancy window", "Wednesday 2 PM - 5 PM is below the weekly average.",
                        "Create Flash Deal", "HIGH"),
                new GrowthInsight("At-risk customers", "Several customers have not returned in 60+ days.",
                        "Send Campaign", "MEDIUM"),
                new GrowthInsight("High performing service", "Hair coloring is trending above other services this month.",
                        "Launch Membership Promotion", "LOW"));
    }

    public MarketingCopyResponse marketingCopy(MarketingCopyRequest request) {
        String offer = request.offer() == null || request.offer().isBlank() ? "a limited-time salon offer" : request.offer();
        return new MarketingCopyResponse("WhatsApp", "Fresh look, special price",
                "Hi! Your salon has opened " + offer + ". Book today and enjoy priority slots before they fill up.");
    }
}
