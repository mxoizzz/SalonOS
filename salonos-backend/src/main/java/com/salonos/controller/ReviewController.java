package com.salonos.controller;

import com.salonos.dto.ManagementDtos.ReviewRequest;
import com.salonos.dto.ManagementDtos.ReviewResponse;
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
@RequestMapping("/reviews")
public class ReviewController {
    private final ManagementService managementService;

    public ReviewController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/salon/{salonId}")
    List<ReviewResponse> bySalon(@PathVariable UUID salonId) {
        return managementService.reviews(salonId);
    }

    @PostMapping
    ReviewResponse create(HttpServletRequest request, @RequestBody ReviewRequest body) {
        return managementService.createReview(RequestUsers.currentUser(request), body);
    }
}
