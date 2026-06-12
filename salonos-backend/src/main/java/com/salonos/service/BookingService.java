package com.salonos.service;

import com.salonos.config.CurrentUser;
import com.salonos.entity.Appointment;
import com.salonos.entity.AppUser;
import com.salonos.entity.FlashDeal;
import com.salonos.entity.ServiceItem;
import com.salonos.entity.Slot;
import com.salonos.entity.StaffMember;
import com.salonos.entity.enums.AppointmentStatus;
import com.salonos.entity.enums.FlashDealStatus;
import com.salonos.dto.BookingDtos.BookingResponse;
import com.salonos.dto.BookingDtos.CancelBookingRequest;
import com.salonos.dto.BookingDtos.CreateBookingRequest;
import com.salonos.dto.BookingDtos.RescheduleBookingRequest;
import com.salonos.dto.BookingDtos.WalkInBookingRequest;
import com.salonos.mapper.BookingMapper;
import com.salonos.repository.AppointmentRepository;
import com.salonos.repository.AppUserRepository;
import com.salonos.repository.FlashDealRepository;
import com.salonos.repository.ServiceItemRepository;
import com.salonos.repository.SlotRepository;
import com.salonos.repository.StaffMemberRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    private final AppointmentRepository appointmentRepository;
    private final ServiceItemRepository serviceRepository;
    private final StaffMemberRepository staffRepository;
    private final SlotRepository slotRepository;
    private final FlashDealRepository flashDealRepository;
    private final AppUserRepository userRepository;
    private final AuthService authService;
    private final BookingMapper mapper;

    public BookingService(AppointmentRepository appointmentRepository, ServiceItemRepository serviceRepository,
            StaffMemberRepository staffRepository, SlotRepository slotRepository, FlashDealRepository flashDealRepository,
            AppUserRepository userRepository, AuthService authService, BookingMapper mapper) {
        this.appointmentRepository = appointmentRepository;
        this.serviceRepository = serviceRepository;
        this.staffRepository = staffRepository;
        this.slotRepository = slotRepository;
        this.flashDealRepository = flashDealRepository;
        this.userRepository = userRepository;
        this.authService = authService;
        this.mapper = mapper;
    }

    @Transactional
    public BookingResponse create(CurrentUser currentUser, CreateBookingRequest request) {
        AppUser customer = authService.syncFromToken(currentUser);
        ServiceItem service = serviceRepository.findById(request.serviceId())
                .orElseThrow(() -> new NotFoundException("Service not found"));
        Slot slot = slotRepository.findById(request.slotId()).orElseThrow(() -> new NotFoundException("Slot not found"));
        if (Boolean.TRUE.equals(slot.getBooked())) {
            throw new IllegalStateException("Slot is already booked");
        }

        StaffMember stylist = request.stylistId() == null ? slot.getStylist()
                : staffRepository.findById(request.stylistId()).orElseThrow(() -> new NotFoundException("Stylist not found"));

        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal total = service.getPrice();
        FlashDeal deal = null;
        if (request.flashDealId() != null) {
            deal = flashDealRepository.findById(request.flashDealId())
                    .orElseThrow(() -> new NotFoundException("Flash deal not found"));
            if (deal.getStatus() != FlashDealStatus.ACTIVE) {
                throw new IllegalStateException("Flash deal is not active");
            }
            discount = service.getPrice().subtract(deal.getDealPrice());
            total = deal.getDealPrice();
            deal.setStatus(FlashDealStatus.BOOKED);
            flashDealRepository.save(deal);
        }

        int pointsToRedeem = Math.max(0, request.loyaltyPointsToRedeem() == null ? 0 : request.loyaltyPointsToRedeem());
        int appliedPoints = Math.min(pointsToRedeem, customer.getLoyaltyPoints());
        BigDecimal loyaltyDiscount = BigDecimal.valueOf(appliedPoints).divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP);
        if (loyaltyDiscount.compareTo(total) > 0) {
            loyaltyDiscount = total;
        }
        total = total.subtract(loyaltyDiscount);
        discount = discount.add(loyaltyDiscount);

        int earned = total.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue() * tierMultiplier(customer);
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() - appliedPoints + earned);
        slot.setBooked(true);

        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setSalon(service.getSalon());
        appointment.setService(service);
        appointment.setStylist(stylist);
        appointment.setSlot(slot);
        appointment.setFlashDeal(deal);
        appointment.setTotalAmount(total);
        appointment.setDiscountApplied(discount);
        appointment.setPointsEarned(earned);
        return mapper.toResponse(appointmentRepository.save(appointment));
    }

    public List<BookingResponse> mine(CurrentUser currentUser) {
        return appointmentRepository.findByCustomerIdOrderByCreatedAtDesc(currentUser.id()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public BookingResponse get(CurrentUser currentUser, UUID id) {
        Appointment appointment = findAppointment(id);
        if (!appointment.getCustomer().getId().equals(currentUser.id())
                && !appointment.getSalon().getOwner().getId().equals(currentUser.id())) {
            throw new ForbiddenException("You cannot view this booking");
        }
        return mapper.toResponse(appointment);
    }

    @Transactional
    public BookingResponse cancel(CurrentUser currentUser, UUID id, CancelBookingRequest request) {
        Appointment appointment = findAppointment(id);
        if (!appointment.getCustomer().getId().equals(currentUser.id())
                && !appointment.getSalon().getOwner().getId().equals(currentUser.id())) {
            throw new ForbiddenException("You cannot cancel this booking");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(request.reason());
        appointment.getSlot().setBooked(false);
        return mapper.toResponse(appointmentRepository.save(appointment));
    }

    public List<BookingResponse> salonBookings(CurrentUser currentUser, UUID salonId) {
        return appointmentRepository.findBySalonIdOrderByCreatedAtDesc(salonId).stream()
                .filter(appointment -> appointment.getSalon().getOwner().getId().equals(currentUser.id()))
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public BookingResponse reschedule(CurrentUser currentUser, UUID id, RescheduleBookingRequest request) {
        Appointment appointment = findAppointment(id);
        if (!appointment.getCustomer().getId().equals(currentUser.id())
                && !appointment.getSalon().getOwner().getId().equals(currentUser.id())) {
            throw new ForbiddenException("You cannot reschedule this booking");
        }
        Slot newSlot = slotRepository.findById(request.slotId()).orElseThrow(() -> new NotFoundException("Slot not found"));
        if (Boolean.TRUE.equals(newSlot.getBooked())) {
            throw new IllegalStateException("Slot is already booked");
        }
        appointment.getSlot().setBooked(false);
        newSlot.setBooked(true);
        appointment.setSlot(newSlot);
        if (request.stylistId() != null) {
            StaffMember stylist = staffRepository.findById(request.stylistId())
                    .orElseThrow(() -> new NotFoundException("Stylist not found"));
            appointment.setStylist(stylist);
        } else {
            appointment.setStylist(newSlot.getStylist());
        }
        return mapper.toResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public BookingResponse walkIn(CurrentUser currentUser, WalkInBookingRequest request) {
        ServiceItem service = serviceRepository.findById(request.serviceId())
                .orElseThrow(() -> new NotFoundException("Service not found"));
        if (!service.getSalon().getOwner().getId().equals(currentUser.id())) {
            throw new ForbiddenException("Only the salon owner can create walk-in bookings");
        }
        AppUser customer = userRepository.findById(request.customerId() == null ? UUID.randomUUID() : request.customerId())
                .orElseGet(AppUser::new);
        if (customer.getId() == null) {
            customer.setId(request.customerId() == null ? UUID.randomUUID() : request.customerId());
        }
        if (request.customerName() != null) {
            customer.setFullName(request.customerName());
        }
        if (request.customerPhone() != null) {
            customer.setPhone(request.customerPhone());
        }
        customer = userRepository.save(customer);
        StaffMember stylist = request.stylistId() == null ? null
                : staffRepository.findById(request.stylistId()).orElseThrow(() -> new NotFoundException("Stylist not found"));

        Slot slot = new Slot();
        slot.setSalon(service.getSalon());
        slot.setStylist(stylist);
        slot.setStartsAt(java.time.Instant.now());
        slot.setEndsAt(java.time.Instant.now().plusSeconds(service.getDurationMinutes() == null ? 3600 : service.getDurationMinutes() * 60L));
        slot.setBooked(true);
        slot = slotRepository.save(slot);

        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setSalon(service.getSalon());
        appointment.setService(service);
        appointment.setStylist(stylist);
        appointment.setSlot(slot);
        appointment.setTotalAmount(service.getPrice());
        appointment.setWalkIn(true);
        appointment.setPointsEarned(service.getPrice().divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue());
        return mapper.toResponse(appointmentRepository.save(appointment));
    }

    private Appointment findAppointment(UUID id) {
        return appointmentRepository.findById(id).orElseThrow(() -> new NotFoundException("Booking not found"));
    }

    private int tierMultiplier(AppUser customer) {
        return switch (customer.getBeautypassTier()) {
            case GOLD -> 2;
            case PREMIUM -> 3;
            default -> 1;
        };
    }
}
