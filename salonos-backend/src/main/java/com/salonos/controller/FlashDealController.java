package com.salonos.controller;

import com.salonos.dto.FlashDealDtos.CreateFlashDealRequest;
import com.salonos.dto.FlashDealDtos.FlashDealResponse;
import com.salonos.service.BookingService;
import com.salonos.service.FlashDealService;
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
@RequestMapping("/flash-deals")
public class FlashDealController {
    private final FlashDealService flashDealService;
    private final BookingService bookingService;

    public FlashDealController(FlashDealService flashDealService, BookingService bookingService) {
        this.flashDealService = flashDealService;
        this.bookingService = bookingService;
    }

    @GetMapping("/nearby")
    List<FlashDealResponse> nearby() {
        return flashDealService.nearby();
    }

    @PostMapping
    FlashDealResponse create(HttpServletRequest servletRequest, @RequestBody CreateFlashDealRequest request) {
        return flashDealService.create(RequestUsers.currentUser(servletRequest), request);
    }

    @PutMapping("/{id}/book")
    Object book(HttpServletRequest servletRequest, @PathVariable UUID id,
            @RequestBody com.salonos.dto.BookingDtos.CreateBookingRequest request) {
        var bookingRequest = new com.salonos.dto.BookingDtos.CreateBookingRequest(
                request.salonId(), request.serviceId(), request.stylistId(), request.slotId(), id,
                request.loyaltyPointsToRedeem());
        return bookingService.create(RequestUsers.currentUser(servletRequest), bookingRequest);
    }

    @GetMapping("/salon/{salonId}")
    List<FlashDealResponse> salonDeals(HttpServletRequest servletRequest, @PathVariable UUID salonId) {
        return flashDealService.salonDeals(RequestUsers.currentUser(servletRequest), salonId);
    }
}
