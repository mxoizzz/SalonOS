package com.salonos.mapper;

import com.salonos.domain.Appointment;
import com.salonos.dto.BookingDtos.BookingResponse;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {
    public BookingResponse toResponse(Appointment appointment) {
        return new BookingResponse(
                appointment.getId(),
                appointment.getCustomer().getId(),
                appointment.getSalon().getId(),
                appointment.getSalon().getName(),
                appointment.getService().getId(),
                appointment.getService().getName(),
                appointment.getStylist() == null ? null : appointment.getStylist().getId(),
                appointment.getStylist() == null ? "Auto assigned" : appointment.getStylist().getName(),
                appointment.getSlot().getId(),
                appointment.getSlot().getStartsAt(),
                appointment.getStatus(),
                appointment.getTotalAmount(),
                appointment.getDiscountApplied(),
                appointment.getPointsEarned(),
                appointment.getCreatedAt());
    }
}
