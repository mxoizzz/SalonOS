package com.salonos.controller;

import com.salonos.dto.BookingDtos.BookingResponse;
import com.salonos.dto.BookingDtos.CancelBookingRequest;
import com.salonos.dto.BookingDtos.CreateBookingRequest;
import com.salonos.dto.BookingDtos.RescheduleBookingRequest;
import com.salonos.dto.BookingDtos.WalkInBookingRequest;
import com.salonos.service.BookingService;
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
@RequestMapping("/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    BookingResponse create(HttpServletRequest servletRequest, @RequestBody CreateBookingRequest request) {
        return bookingService.create(RequestUsers.currentUser(servletRequest), request);
    }

    @GetMapping("/my")
    List<BookingResponse> mine(HttpServletRequest servletRequest) {
        return bookingService.mine(RequestUsers.currentUser(servletRequest));
    }

    @GetMapping("/{id}")
    BookingResponse get(HttpServletRequest servletRequest, @PathVariable UUID id) {
        return bookingService.get(RequestUsers.currentUser(servletRequest), id);
    }

    @PutMapping("/{id}/cancel")
    BookingResponse cancel(HttpServletRequest servletRequest, @PathVariable UUID id,
            @RequestBody CancelBookingRequest request) {
        return bookingService.cancel(RequestUsers.currentUser(servletRequest), id, request);
    }

    @PutMapping("/{id}/reschedule")
    BookingResponse reschedule(HttpServletRequest servletRequest, @PathVariable UUID id,
            @RequestBody RescheduleBookingRequest request) {
        return bookingService.reschedule(RequestUsers.currentUser(servletRequest), id, request);
    }

    @PostMapping("/walk-in")
    BookingResponse walkIn(HttpServletRequest servletRequest, @RequestBody WalkInBookingRequest request) {
        return bookingService.walkIn(RequestUsers.currentUser(servletRequest), request);
    }

    @GetMapping("/salon/{salonId}")
    List<BookingResponse> salonBookings(HttpServletRequest servletRequest, @PathVariable UUID salonId) {
        return bookingService.salonBookings(RequestUsers.currentUser(servletRequest), salonId);
    }
}
