package com.salonos.controller;

import com.salonos.dto.ManagementDtos.LoyaltyResponse;
import com.salonos.dto.ManagementDtos.MembershipRequest;
import com.salonos.service.ManagementService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class LoyaltyController {
    private final ManagementService managementService;

    public LoyaltyController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/loyalty/me")
    LoyaltyResponse loyalty(HttpServletRequest request) {
        return managementService.loyalty(RequestUsers.currentUser(request));
    }

    @GetMapping("/membership/me")
    LoyaltyResponse membership(HttpServletRequest request) {
        return managementService.loyalty(RequestUsers.currentUser(request));
    }

    @PutMapping("/membership/me")
    LoyaltyResponse updateMembership(HttpServletRequest request, @RequestBody MembershipRequest body) {
        return managementService.updateMembership(RequestUsers.currentUser(request), body);
    }
}
