package com.salonos.service;

import com.salonos.config.CurrentUser;
import com.salonos.dto.BookingDtos.BookingResponse;
import com.salonos.dto.ManagementDtos.AdminPlatformSummary;
import com.salonos.dto.ManagementDtos.AnalyticsPoint;
import com.salonos.dto.ManagementDtos.CustomerProfile;
import com.salonos.dto.ManagementDtos.LoyaltyResponse;
import com.salonos.dto.ManagementDtos.MembershipRequest;
import com.salonos.dto.ManagementDtos.OccupancyResponse;
import com.salonos.dto.ManagementDtos.ReviewRequest;
import com.salonos.dto.ManagementDtos.ReviewResponse;
import com.salonos.dto.ManagementDtos.SalonImageRequest;
import com.salonos.dto.ManagementDtos.SalonImageResponse;
import com.salonos.dto.ManagementDtos.ServiceManagementResponse;
import com.salonos.dto.ManagementDtos.ServiceRequest;
import com.salonos.dto.ManagementDtos.SlotManagementResponse;
import com.salonos.dto.ManagementDtos.SlotRequest;
import com.salonos.dto.ManagementDtos.StaffManagementResponse;
import com.salonos.dto.ManagementDtos.StaffRequest;
import com.salonos.entity.AppUser;
import com.salonos.entity.Review;
import com.salonos.entity.Salon;
import com.salonos.entity.SalonImage;
import com.salonos.entity.ServiceItem;
import com.salonos.entity.Slot;
import com.salonos.entity.StaffMember;
import com.salonos.mapper.BookingMapper;
import com.salonos.mapper.ReviewMapper;
import com.salonos.mapper.SalonMapper;
import com.salonos.repository.AppUserRepository;
import com.salonos.repository.AppointmentRepository;
import com.salonos.repository.ReviewRepository;
import com.salonos.repository.SalonImageRepository;
import com.salonos.repository.SalonRepository;
import com.salonos.repository.ServiceItemRepository;
import com.salonos.repository.SlotRepository;
import com.salonos.repository.StaffMemberRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManagementService {
    private final SalonService salonService;
    private final AuthService authService;
    private final AppUserRepository userRepository;
    private final SalonRepository salonRepository;
    private final ServiceItemRepository serviceRepository;
    private final StaffMemberRepository staffRepository;
    private final SlotRepository slotRepository;
    private final AppointmentRepository appointmentRepository;
    private final ReviewRepository reviewRepository;
    private final SalonImageRepository imageRepository;
    private final SalonMapper salonMapper;
    private final BookingMapper bookingMapper;
    private final ReviewMapper reviewMapper;

    public ManagementService(SalonService salonService, AuthService authService, AppUserRepository userRepository,
            SalonRepository salonRepository, ServiceItemRepository serviceRepository,
            StaffMemberRepository staffRepository, SlotRepository slotRepository,
            AppointmentRepository appointmentRepository, ReviewRepository reviewRepository,
            SalonImageRepository imageRepository, SalonMapper salonMapper, BookingMapper bookingMapper,
            ReviewMapper reviewMapper) {
        this.salonService = salonService;
        this.authService = authService;
        this.userRepository = userRepository;
        this.salonRepository = salonRepository;
        this.serviceRepository = serviceRepository;
        this.staffRepository = staffRepository;
        this.slotRepository = slotRepository;
        this.appointmentRepository = appointmentRepository;
        this.reviewRepository = reviewRepository;
        this.imageRepository = imageRepository;
        this.salonMapper = salonMapper;
        this.bookingMapper = bookingMapper;
        this.reviewMapper = reviewMapper;
    }

    public List<ServiceManagementResponse> services(CurrentUser user, UUID salonId) {
        requireOwner(user, salonId);
        return serviceRepository.findBySalonId(salonId).stream().map(salonMapper::toServiceManagementResponse).toList();
    }

    @Transactional
    public ServiceManagementResponse createService(CurrentUser user, UUID salonId, ServiceRequest request) {
        Salon salon = requireOwner(user, salonId);
        ServiceItem service = new ServiceItem();
        service.setSalon(salon);
        applyService(service, request);
        return salonMapper.toServiceManagementResponse(serviceRepository.save(service));
    }

    @Transactional
    public ServiceManagementResponse updateService(CurrentUser user, UUID id, ServiceRequest request) {
        ServiceItem service = serviceRepository.findById(id).orElseThrow(() -> new NotFoundException("Service not found"));
        requireOwner(user, service.getSalon().getId());
        applyService(service, request);
        return salonMapper.toServiceManagementResponse(serviceRepository.save(service));
    }

    @Transactional
    public ServiceManagementResponse deactivateService(CurrentUser user, UUID id) {
        ServiceItem service = serviceRepository.findById(id).orElseThrow(() -> new NotFoundException("Service not found"));
        requireOwner(user, service.getSalon().getId());
        service.setActive(false);
        return salonMapper.toServiceManagementResponse(serviceRepository.save(service));
    }

    public List<StaffManagementResponse> staff(CurrentUser user, UUID salonId) {
        requireOwner(user, salonId);
        return staffRepository.findBySalonId(salonId).stream().map(salonMapper::toStaffManagementResponse).toList();
    }

    @Transactional
    public StaffManagementResponse createStaff(CurrentUser user, UUID salonId, StaffRequest request) {
        Salon salon = requireOwner(user, salonId);
        StaffMember staff = new StaffMember();
        staff.setSalon(salon);
        applyStaff(staff, request);
        return salonMapper.toStaffManagementResponse(staffRepository.save(staff));
    }

    @Transactional
    public StaffManagementResponse updateStaff(CurrentUser user, UUID id, StaffRequest request) {
        StaffMember staff = staffRepository.findById(id).orElseThrow(() -> new NotFoundException("Staff member not found"));
        requireOwner(user, staff.getSalon().getId());
        applyStaff(staff, request);
        return salonMapper.toStaffManagementResponse(staffRepository.save(staff));
    }

    @Transactional
    public StaffManagementResponse deactivateStaff(CurrentUser user, UUID id) {
        StaffMember staff = staffRepository.findById(id).orElseThrow(() -> new NotFoundException("Staff member not found"));
        requireOwner(user, staff.getSalon().getId());
        staff.setActive(false);
        return salonMapper.toStaffManagementResponse(staffRepository.save(staff));
    }

    public List<SlotManagementResponse> slots(CurrentUser user, UUID salonId) {
        requireOwner(user, salonId);
        return slotRepository.findBySalonIdOrderByStartsAtAsc(salonId).stream().map(salonMapper::toSlotManagementResponse).toList();
    }

    @Transactional
    public SlotManagementResponse createSlot(CurrentUser user, SlotRequest request) {
        Salon salon = requireOwner(user, request.salonId());
        Slot slot = new Slot();
        slot.setSalon(salon);
        if (request.stylistId() != null) {
            slot.setStylist(staffRepository.findById(request.stylistId())
                    .orElseThrow(() -> new NotFoundException("Staff member not found")));
        }
        slot.setStartsAt(request.startsAt());
        slot.setEndsAt(request.endsAt());
        return salonMapper.toSlotManagementResponse(slotRepository.save(slot));
    }

    @Transactional
    public SlotManagementResponse deactivateSlot(CurrentUser user, UUID id) {
        Slot slot = slotRepository.findById(id).orElseThrow(() -> new NotFoundException("Slot not found"));
        requireOwner(user, slot.getSalon().getId());
        slot.setActive(false);
        return salonMapper.toSlotManagementResponse(slotRepository.save(slot));
    }

    public List<ReviewResponse> reviews(UUID salonId) {
        return reviewRepository.findBySalonIdOrderByCreatedAtDesc(salonId).stream().map(reviewMapper::toResponse).toList();
    }

    @Transactional
    public ReviewResponse createReview(CurrentUser user, ReviewRequest request) {
        AppUser customer = authService.syncFromToken(user);
        Review review = new Review();
        review.setSalon(salonService.findSalon(request.salonId()));
        review.setCustomer(customer);
        review.setRating(Math.max(1, Math.min(5, request.rating())));
        review.setComment(request.comment());
        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    public List<SalonImageResponse> images(UUID salonId) {
        return imageRepository.findBySalonIdOrderBySortOrderAsc(salonId).stream().map(salonMapper::toImageResponse).toList();
    }

    @Transactional
    public SalonImageResponse addImage(CurrentUser user, UUID salonId, SalonImageRequest request) {
        Salon salon = requireOwner(user, salonId);
        SalonImage image = new SalonImage();
        image.setSalon(salon);
        image.setImageUrl(request.imageUrl());
        image.setCaption(request.caption());
        image.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        return salonMapper.toImageResponse(imageRepository.save(image));
    }

    public List<CustomerProfile> customers(CurrentUser user, UUID salonId, String segment) {
        requireOwner(user, salonId);
        return appointmentRepository.customerRollups(salonId).stream()
                .map(row -> customerProfile(salonId, (UUID) row[0], ((Number) row[1]).intValue(),
                        (BigDecimal) row[2], (Instant) row[3], false))
                .filter(profile -> segment == null || segment.isBlank() || profile.segment().equalsIgnoreCase(segment))
                .toList();
    }

    public CustomerProfile customer(CurrentUser user, UUID salonId, UUID customerId) {
        requireOwner(user, salonId);
        var visits = appointmentRepository.findBySalonIdAndCustomerIdOrderByCreatedAtDesc(salonId, customerId);
        BigDecimal spend = visits.stream().map(visit -> visit.getTotalAmount() == null ? BigDecimal.ZERO : visit.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Instant last = visits.stream().map(visit -> visit.getCreatedAt()).findFirst().orElse(null);
        return customerProfile(salonId, customerId, visits.size(), spend, last, true);
    }

    public LoyaltyResponse loyalty(CurrentUser user) {
        AppUser customer = authService.syncFromToken(user);
        return new LoyaltyResponse(customer.getId(), customer.getBeautypassTier(), customer.getLoyaltyPoints(),
                BigDecimal.valueOf(customer.getLoyaltyPoints()).divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP));
    }

    @Transactional
    public LoyaltyResponse updateMembership(CurrentUser user, MembershipRequest request) {
        AppUser customer = authService.syncFromToken(user);
        customer.setBeautypassTier(request.tier());
        customer = userRepository.save(customer);
        return new LoyaltyResponse(customer.getId(), customer.getBeautypassTier(), customer.getLoyaltyPoints(),
                BigDecimal.valueOf(customer.getLoyaltyPoints()).divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP));
    }

    public List<AnalyticsPoint> revenueByService(CurrentUser user, UUID salonId) {
        requireOwner(user, salonId);
        return appointmentRepository.revenueByService(salonId).stream()
                .map(row -> new AnalyticsPoint((String) row[0], (BigDecimal) row[1], ((Number) row[2]).longValue()))
                .toList();
    }

    public List<AnalyticsPoint> revenueByStylist(CurrentUser user, UUID salonId) {
        requireOwner(user, salonId);
        return appointmentRepository.revenueByStylist(salonId).stream()
                .map(row -> new AnalyticsPoint((String) row[0], (BigDecimal) row[1], ((Number) row[2]).longValue()))
                .toList();
    }

    public OccupancyResponse occupancy(CurrentUser user, UUID salonId) {
        requireOwner(user, salonId);
        long totalSlots = slotRepository.findBySalonIdOrderByStartsAtAsc(salonId).size();
        long booked = slotRepository.countBySalonIdAndBookedTrue(salonId);
        double rate = totalSlots == 0 ? 0 : Math.round((booked * 1000.0) / totalSlots) / 10.0;
        return new OccupancyResponse(totalSlots, booked, rate);
    }

    public AdminPlatformSummary adminSummary() {
        BigDecimal revenue = appointmentRepository.findAll().stream()
                .map(appointment -> appointment.getTotalAmount() == null ? BigDecimal.ZERO : appointment.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new AdminPlatformSummary(userRepository.count(), salonRepository.count(), appointmentRepository.count(), revenue);
    }

    @Transactional
    public Object verifySalon(UUID salonId, boolean verified) {
        Salon salon = salonService.findSalon(salonId);
        salon.setVerified(verified);
        return salonRepository.save(salon).getId();
    }

    private CustomerProfile customerProfile(UUID salonId, UUID customerId, int visitCount, BigDecimal spend,
            Instant lastVisitAt, boolean includeVisits) {
        AppUser customer = userRepository.findById(customerId).orElseThrow(() -> new NotFoundException("Customer not found"));
        String segment = lastVisitAt == null ? "new"
                : lastVisitAt.isBefore(Instant.now().minus(90, ChronoUnit.DAYS)) ? "lost"
                : lastVisitAt.isBefore(Instant.now().minus(60, ChronoUnit.DAYS)) ? "at-risk"
                : visitCount >= 3 ? "loyal" : "new";
        List<BookingResponse> visits = includeVisits
                ? appointmentRepository.findBySalonIdAndCustomerIdOrderByCreatedAtDesc(salonId, customerId).stream()
                        .map(bookingMapper::toResponse).toList()
                : List.of();
        return new CustomerProfile(customer.getId(), customer.getEmail(), customer.getFullName(), customer.getPhone(),
                visitCount, spend, lastVisitAt, segment, visits);
    }

    private Salon requireOwner(CurrentUser user, UUID salonId) {
        Salon salon = salonService.findSalon(salonId);
        if (!salon.getOwner().getId().equals(user.id())) {
            throw new ForbiddenException("Only the salon owner can access this resource");
        }
        return salon;
    }

    private void applyService(ServiceItem service, ServiceRequest request) {
        service.setName(request.name());
        service.setDescription(request.description());
        service.setPrice(request.price());
        service.setDurationMinutes(request.durationMinutes());
        service.setCategory(request.category());
        service.setAssignedStylistIds(request.assignedStylistIds() == null ? null
                : request.assignedStylistIds().stream().map(UUID::toString).collect(Collectors.joining(",")));
    }

    private void applyStaff(StaffMember staff, StaffRequest request) {
        staff.setName(request.name());
        staff.setPhotoUrl(request.photoUrl());
        staff.setBio(request.bio());
        staff.setSpecialties(request.specialties());
        staff.setWeeklyAvailability(request.weeklyAvailability());
        staff.setTimeOffNotes(request.timeOffNotes());
    }
}
