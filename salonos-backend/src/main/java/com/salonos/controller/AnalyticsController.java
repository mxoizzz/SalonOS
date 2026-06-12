package com.salonos.controller;

import com.salonos.dto.ManagementDtos.AnalyticsPoint;
import com.salonos.dto.ManagementDtos.OccupancyResponse;
import com.salonos.service.ManagementService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {
    private final ManagementService managementService;

    public AnalyticsController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/salon/{salonId}/revenue/top-services")
    List<AnalyticsPoint> topServices(HttpServletRequest request, @PathVariable UUID salonId) {
        return managementService.revenueByService(RequestUsers.currentUser(request), salonId);
    }

    @GetMapping("/salon/{salonId}/revenue/top-stylists")
    List<AnalyticsPoint> topStylists(HttpServletRequest request, @PathVariable UUID salonId) {
        return managementService.revenueByStylist(RequestUsers.currentUser(request), salonId);
    }

    @GetMapping("/salon/{salonId}/occupancy")
    OccupancyResponse occupancy(HttpServletRequest request, @PathVariable UUID salonId) {
        return managementService.occupancy(RequestUsers.currentUser(request), salonId);
    }

    @GetMapping("/salon/{salonId}/occupancy/heatmap")
    Map<String, Object> heatmap(HttpServletRequest request, @PathVariable UUID salonId) {
        return Map.of("salonId", salonId, "occupancy", managementService.occupancy(RequestUsers.currentUser(request), salonId));
    }

    @GetMapping("/salon/{salonId}/occupancy/underutilized")
    Map<String, Object> underutilized(HttpServletRequest request, @PathVariable UUID salonId) {
        return Map.of("salonId", salonId, "threshold", "below 50%", "windows", List.of());
    }

    @GetMapping("/salon/{salonId}/cancellations")
    Map<String, Object> cancellations(@PathVariable UUID salonId) {
        return Map.of("salonId", salonId, "reasons", List.of());
    }
}
