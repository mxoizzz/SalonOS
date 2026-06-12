package com.salonos.controller;

import com.salonos.dto.ManagementDtos.CustomerProfile;
import com.salonos.service.ManagementService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final ManagementService managementService;

    public CustomerController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/salon/{salonId}")
    List<CustomerProfile> bySalon(HttpServletRequest request, @PathVariable UUID salonId,
            @RequestParam(required = false) String segment) {
        return managementService.customers(RequestUsers.currentUser(request), salonId, segment);
    }

    @GetMapping("/salon/{salonId}/{customerId}")
    CustomerProfile profile(HttpServletRequest request, @PathVariable UUID salonId, @PathVariable UUID customerId) {
        return managementService.customer(RequestUsers.currentUser(request), salonId, customerId);
    }
}
