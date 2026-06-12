package com.salonos.service;

import com.salonos.config.CurrentUser;
import com.salonos.domain.Salon;
import com.salonos.domain.enums.AppointmentStatus;
import com.salonos.repository.AppointmentRepository;
import com.salonos.repository.SlotRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
    private final SalonService salonService;
    private final AppointmentRepository appointmentRepository;
    private final SlotRepository slotRepository;

    public DashboardService(SalonService salonService, AppointmentRepository appointmentRepository,
            SlotRepository slotRepository) {
        this.salonService = salonService;
        this.appointmentRepository = appointmentRepository;
        this.slotRepository = slotRepository;
    }

    public DashboardSummary summary(CurrentUser currentUser, UUID salonId) {
        Salon salon = salonService.findSalon(salonId);
        if (!salon.getOwner().getId().equals(currentUser.id())) {
            throw new ForbiddenException("Only the salon owner can view dashboard analytics");
        }
        var zone = ZoneId.systemDefault();
        var start = LocalDate.now(zone).atStartOfDay(zone).toInstant();
        var end = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant();
        long bookings = appointmentRepository.countBySalonIdAndStatusAndCreatedAtBetween(salonId, AppointmentStatus.CONFIRMED, start, end);
        BigDecimal revenue = appointmentRepository.revenueBetween(salonId, start, end);
        long openSlots = slotRepository.findBySalonIdAndBookedFalseAndStartsAtAfterOrderByStartsAtAsc(salonId, start).size();
        double occupancy = bookings + openSlots == 0 ? 0 : (bookings * 100.0) / (bookings + openSlots);
        return new DashboardSummary(bookings, revenue, Math.round(occupancy * 10.0) / 10.0, 0, 0);
    }

    public record DashboardSummary(long todaysBookings, BigDecimal todaysRevenue, double occupancyRate,
            long newCustomers, long returningCustomers) {
    }
}
