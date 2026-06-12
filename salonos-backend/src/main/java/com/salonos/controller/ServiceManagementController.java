package com.salonos.controller;

import com.salonos.dto.ManagementDtos.ServiceManagementResponse;
import com.salonos.dto.ManagementDtos.ServiceRequest;
import com.salonos.service.ManagementService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/services")
public class ServiceManagementController {
    private final ManagementService managementService;

    public ServiceManagementController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/salon/{salonId}")
    List<ServiceManagementResponse> bySalon(HttpServletRequest request, @PathVariable UUID salonId) {
        return managementService.services(RequestUsers.currentUser(request), salonId);
    }

    @PostMapping("/salon/{salonId}")
    ServiceManagementResponse create(HttpServletRequest request, @PathVariable UUID salonId,
            @RequestBody ServiceRequest body) {
        return managementService.createService(RequestUsers.currentUser(request), salonId, body);
    }

    @PutMapping("/{id}")
    ServiceManagementResponse update(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody ServiceRequest body) {
        return managementService.updateService(RequestUsers.currentUser(request), id, body);
    }

    @PutMapping("/{id}/deactivate")
    ServiceManagementResponse deactivate(HttpServletRequest request, @PathVariable UUID id) {
        return managementService.deactivateService(RequestUsers.currentUser(request), id);
    }
}
