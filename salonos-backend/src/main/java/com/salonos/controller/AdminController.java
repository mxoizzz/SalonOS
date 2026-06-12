package com.salonos.controller;

import com.salonos.dto.ManagementDtos.AdminPlatformSummary;
import com.salonos.repository.AppUserRepository;
import com.salonos.repository.SalonRepository;
import com.salonos.service.ManagementService;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final ManagementService managementService;
    private final AppUserRepository userRepository;
    private final SalonRepository salonRepository;

    public AdminController(ManagementService managementService, AppUserRepository userRepository,
            SalonRepository salonRepository) {
        this.managementService = managementService;
        this.userRepository = userRepository;
        this.salonRepository = salonRepository;
    }

    @GetMapping("/analytics/summary")
    AdminPlatformSummary summary() {
        return managementService.adminSummary();
    }

    @GetMapping("/users")
    Object users() {
        return userRepository.findAll();
    }

    @GetMapping("/salons")
    Object salons() {
        return salonRepository.findAll();
    }

    @PutMapping("/salons/{salonId}/verification")
    Map<String, Object> verify(@PathVariable UUID salonId, @RequestParam(defaultValue = "true") boolean verified) {
        return Map.of("salonId", managementService.verifySalon(salonId, verified), "verified", verified);
    }
}
