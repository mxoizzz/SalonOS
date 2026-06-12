package com.salonos.controller;

import com.salonos.service.DashboardService;
import com.salonos.service.DashboardService.DashboardSummary;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/salon/{salonId}/summary")
    DashboardSummary summary(HttpServletRequest servletRequest, @PathVariable UUID salonId) {
        return dashboardService.summary(RequestUsers.currentUser(servletRequest), salonId);
    }
}
