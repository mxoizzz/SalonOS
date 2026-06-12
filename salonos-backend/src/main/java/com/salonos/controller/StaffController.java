package com.salonos.controller;

import com.salonos.dto.ManagementDtos.StaffManagementResponse;
import com.salonos.dto.ManagementDtos.StaffRequest;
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
@RequestMapping("/staff")
public class StaffController {
    private final ManagementService managementService;

    public StaffController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/salon/{salonId}")
    List<StaffManagementResponse> bySalon(HttpServletRequest request, @PathVariable UUID salonId) {
        return managementService.staff(RequestUsers.currentUser(request), salonId);
    }

    @PostMapping("/salon/{salonId}")
    StaffManagementResponse create(HttpServletRequest request, @PathVariable UUID salonId,
            @RequestBody StaffRequest body) {
        return managementService.createStaff(RequestUsers.currentUser(request), salonId, body);
    }

    @PutMapping("/{id}")
    StaffManagementResponse update(HttpServletRequest request, @PathVariable UUID id, @RequestBody StaffRequest body) {
        return managementService.updateStaff(RequestUsers.currentUser(request), id, body);
    }

    @PutMapping("/{id}/deactivate")
    StaffManagementResponse deactivate(HttpServletRequest request, @PathVariable UUID id) {
        return managementService.deactivateStaff(RequestUsers.currentUser(request), id);
    }
}
