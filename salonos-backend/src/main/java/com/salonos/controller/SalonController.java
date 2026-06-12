package com.salonos.controller;

import com.salonos.dto.SalonDtos.SalonDetail;
import com.salonos.dto.SalonDtos.SalonRequest;
import com.salonos.dto.SalonDtos.SalonSummary;
import com.salonos.service.SalonService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/salons")
public class SalonController {
    private final SalonService salonService;

    public SalonController(SalonService salonService) {
        this.salonService = salonService;
    }

    @GetMapping("/nearby")
    List<SalonSummary> nearby(@RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(defaultValue = "10") Double radiusKm) {
        return salonService.nearby(lat, lng, radiusKm);
    }

    @GetMapping("/trending")
    List<SalonSummary> trending() {
        return salonService.trending();
    }

    @GetMapping("/search")
    List<SalonSummary> search(@RequestParam(required = false) String query,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) String priceRange) {
        return salonService.search(query, minRating, priceRange);
    }

    @GetMapping("/{id}")
    SalonDetail detail(@PathVariable UUID id) {
        return salonService.detail(id);
    }

    @PostMapping
    SalonSummary create(HttpServletRequest servletRequest, @RequestBody SalonRequest request) {
        return salonService.create(RequestUsers.currentUser(servletRequest), request);
    }

    @PutMapping("/{id}")
    SalonSummary update(HttpServletRequest servletRequest, @PathVariable UUID id, @RequestBody SalonRequest request) {
        return salonService.update(RequestUsers.currentUser(servletRequest), id, request);
    }
}
