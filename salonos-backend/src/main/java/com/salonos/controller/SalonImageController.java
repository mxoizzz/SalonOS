package com.salonos.controller;

import com.salonos.dto.ManagementDtos.SalonImageRequest;
import com.salonos.dto.ManagementDtos.SalonImageResponse;
import com.salonos.service.ManagementService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/salon-images")
public class SalonImageController {
    private final ManagementService managementService;

    public SalonImageController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/salon/{salonId}")
    List<SalonImageResponse> bySalon(@PathVariable UUID salonId) {
        return managementService.images(salonId);
    }

    @PostMapping("/salon/{salonId}")
    SalonImageResponse create(HttpServletRequest request, @PathVariable UUID salonId,
            @RequestBody SalonImageRequest body) {
        return managementService.addImage(RequestUsers.currentUser(request), salonId, body);
    }
}
