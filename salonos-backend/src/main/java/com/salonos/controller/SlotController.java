package com.salonos.controller;

import com.salonos.dto.ManagementDtos.SlotManagementResponse;
import com.salonos.dto.ManagementDtos.SlotRequest;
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
@RequestMapping("/slots")
public class SlotController {
    private final ManagementService managementService;

    public SlotController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/salon/{salonId}")
    List<SlotManagementResponse> bySalon(HttpServletRequest request, @PathVariable UUID salonId) {
        return managementService.slots(RequestUsers.currentUser(request), salonId);
    }

    @PostMapping
    SlotManagementResponse create(HttpServletRequest request, @RequestBody SlotRequest body) {
        return managementService.createSlot(RequestUsers.currentUser(request), body);
    }

    @PutMapping("/{id}/deactivate")
    SlotManagementResponse deactivate(HttpServletRequest request, @PathVariable UUID id) {
        return managementService.deactivateSlot(RequestUsers.currentUser(request), id);
    }
}
