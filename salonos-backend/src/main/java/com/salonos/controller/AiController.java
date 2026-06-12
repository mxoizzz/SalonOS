package com.salonos.controller;

import com.salonos.dto.AiDtos.BeautyAdvisorRequest;
import com.salonos.dto.AiDtos.BeautyAdvisorResponse;
import com.salonos.dto.AiDtos.GrowthInsight;
import com.salonos.dto.AiDtos.MarketingCopyRequest;
import com.salonos.dto.AiDtos.MarketingCopyResponse;
import com.salonos.service.AiService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class AiController {
    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/beauty-advisor")
    BeautyAdvisorResponse beautyAdvisor(@RequestBody BeautyAdvisorRequest request) {
        return aiService.beautyAdvisor(request);
    }

    @GetMapping("/growth-insights/{salonId}")
    List<GrowthInsight> growthInsights(@PathVariable UUID salonId) {
        return aiService.growthInsights(salonId);
    }

    @PostMapping("/marketing-copy")
    MarketingCopyResponse marketingCopy(@RequestBody MarketingCopyRequest request) {
        return aiService.marketingCopy(request);
    }
}
