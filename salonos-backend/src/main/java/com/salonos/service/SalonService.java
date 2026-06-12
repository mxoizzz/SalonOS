package com.salonos.service;

import com.salonos.config.CurrentUser;
import com.salonos.domain.AppUser;
import com.salonos.domain.Salon;
import com.salonos.dto.SalonDtos.SalonDetail;
import com.salonos.dto.SalonDtos.SalonRequest;
import com.salonos.dto.SalonDtos.SalonSummary;
import com.salonos.mapper.SalonMapper;
import com.salonos.repository.SalonRepository;
import com.salonos.repository.ServiceItemRepository;
import com.salonos.repository.SlotRepository;
import com.salonos.repository.StaffMemberRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalonService {
    private final SalonRepository salonRepository;
    private final ServiceItemRepository serviceRepository;
    private final StaffMemberRepository staffRepository;
    private final SlotRepository slotRepository;
    private final AuthService authService;
    private final SalonMapper mapper;

    public SalonService(SalonRepository salonRepository, ServiceItemRepository serviceRepository,
            StaffMemberRepository staffRepository, SlotRepository slotRepository, AuthService authService,
            SalonMapper mapper) {
        this.salonRepository = salonRepository;
        this.serviceRepository = serviceRepository;
        this.staffRepository = staffRepository;
        this.slotRepository = slotRepository;
        this.authService = authService;
        this.mapper = mapper;
    }

    public List<SalonSummary> nearby(Double lat, Double lng, Double radiusKm) {
        return salonRepository.findByActiveTrueOrderByRatingDesc().stream()
                .filter(salon -> lat == null || lng == null || distanceKm(lat, lng, salon) <= (radiusKm == null ? 10 : radiusKm))
                .sorted(Comparator.comparing(Salon::getRating).reversed())
                .map(this::toSummary)
                .toList();
    }

    public List<SalonSummary> trending() {
        return salonRepository.findByActiveTrueOrderByRatingDesc().stream().limit(10).map(this::toSummary).toList();
    }

    public List<SalonSummary> search(String query, BigDecimal minRating, String priceRange) {
        return salonRepository.search(blankToNull(query), minRating, blankToNull(priceRange)).stream()
                .map(this::toSummary)
                .toList();
    }

    public SalonDetail detail(UUID id) {
        Salon salon = findSalon(id);
        var services = serviceRepository.findBySalonIdAndActiveTrue(id).stream().map(mapper::toServiceResponse).toList();
        var staff = staffRepository.findBySalonIdAndActiveTrue(id).stream().map(mapper::toStaffResponse).toList();
        var slots = slotRepository.findBySalonIdAndBookedFalseAndStartsAtAfterOrderByStartsAtAsc(id, Instant.now())
                .stream().map(mapper::toSlotResponse).toList();
        return new SalonDetail(toSummary(salon), services, staff, slots);
    }

    @Transactional
    public SalonSummary create(CurrentUser currentUser, SalonRequest request) {
        AppUser owner = authService.syncFromToken(currentUser);
        Salon salon = new Salon();
        applyRequest(salon, request);
        salon.setOwner(owner);
        return toSummary(salonRepository.save(salon));
    }

    @Transactional
    public SalonSummary update(CurrentUser currentUser, UUID id, SalonRequest request) {
        Salon salon = findSalon(id);
        if (!salon.getOwner().getId().equals(currentUser.id())) {
            throw new ForbiddenException("Only the salon owner can update this salon");
        }
        applyRequest(salon, request);
        return toSummary(salonRepository.save(salon));
    }

    public Salon findSalon(UUID id) {
        return salonRepository.findById(id).orElseThrow(() -> new NotFoundException("Salon not found"));
    }

    private SalonSummary toSummary(Salon salon) {
        long slotCount = slotRepository.findBySalonIdAndBookedFalseAndStartsAtAfterOrderByStartsAtAsc(salon.getId(), Instant.now()).size();
        return mapper.toSummary(salon, slotCount);
    }

    private void applyRequest(Salon salon, SalonRequest request) {
        salon.setName(request.name());
        salon.setDescription(request.description());
        salon.setAddress(request.address());
        salon.setLatitude(request.latitude());
        salon.setLongitude(request.longitude());
        salon.setPriceRange(request.priceRange() == null ? "mid-range" : request.priceRange());
        salon.setCoverPhotoUrl(request.coverPhotoUrl());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private double distanceKm(Double lat, Double lng, Salon salon) {
        if (salon.getLatitude() == null || salon.getLongitude() == null) {
            return 0;
        }
        double lat2 = salon.getLatitude().doubleValue();
        double lng2 = salon.getLongitude().doubleValue();
        double earthRadiusKm = 6371;
        double dLat = Math.toRadians(lat2 - lat);
        double dLng = Math.toRadians(lng2 - lng);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
