package com.salonos.config;

import com.salonos.domain.AppUser;
import com.salonos.domain.FlashDeal;
import com.salonos.domain.Salon;
import com.salonos.domain.ServiceItem;
import com.salonos.domain.Slot;
import com.salonos.domain.StaffMember;
import com.salonos.domain.enums.UserRole;
import com.salonos.repository.AppUserRepository;
import com.salonos.repository.FlashDealRepository;
import com.salonos.repository.SalonRepository;
import com.salonos.repository.ServiceItemRepository;
import com.salonos.repository.SlotRepository;
import com.salonos.repository.StaffMemberRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoDataSeeder implements CommandLineRunner {
    private final AppUserRepository userRepository;
    private final SalonRepository salonRepository;
    private final ServiceItemRepository serviceRepository;
    private final StaffMemberRepository staffRepository;
    private final SlotRepository slotRepository;
    private final FlashDealRepository flashDealRepository;

    public DemoDataSeeder(AppUserRepository userRepository, SalonRepository salonRepository,
            ServiceItemRepository serviceRepository, StaffMemberRepository staffRepository, SlotRepository slotRepository,
            FlashDealRepository flashDealRepository) {
        this.userRepository = userRepository;
        this.salonRepository = salonRepository;
        this.serviceRepository = serviceRepository;
        this.staffRepository = staffRepository;
        this.slotRepository = slotRepository;
        this.flashDealRepository = flashDealRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!salonRepository.findByActiveTrueOrderByRatingDesc().isEmpty()) {
            return;
        }

        AppUser owner = new AppUser();
        owner.setId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        owner.setEmail("owner@salonos.demo");
        owner.setFullName("Demo Salon Owner");
        owner.setRole(UserRole.SALON_OWNER);
        userRepository.save(owner);

        Salon salon = salon("Luxe Layers Studio", owner, "Premium hair, skin, and bridal services.",
                "Bandra West, Mumbai", "premium", "19.0607", "72.8362", "4.8");
        salonRepository.save(salon);

        ServiceItem haircut = service(salon, "Signature Haircut", "Consultation, wash, cut, and styling.",
                "1200", 60, "haircut");
        ServiceItem facial = service(salon, "Hydrating Facial", "Brightening facial for dry and uneven skin.",
                "1800", 75, "facial");
        serviceRepository.save(haircut);
        serviceRepository.save(facial);

        StaffMember stylist = staff(salon, "Aarav Mehta", "Layered cuts, color correction, styling");
        staffRepository.save(stylist);

        Slot slot = slot(salon, stylist, Instant.now().plus(3, ChronoUnit.HOURS), 60);
        slotRepository.save(slot);

        FlashDeal deal = new FlashDeal();
        deal.setSalon(salon);
        deal.setSlot(slot);
        deal.setService(haircut);
        deal.setDiscountPercent(25);
        deal.setOriginalPrice(haircut.getPrice());
        deal.setDealPrice(new BigDecimal("900.00"));
        deal.setExpiresAt(slot.getStartsAt());
        flashDealRepository.save(deal);

        Salon salon2 = salon("Glow Haus", owner, "Fast facials, grooming, and everyday beauty care.",
                "Indiranagar, Bengaluru", "mid-range", "12.9784", "77.6408", "4.6");
        salonRepository.save(salon2);
        serviceRepository.save(service(salon2, "Express Cleanup", "Quick cleanup and glow treatment.", "799", 40, "facial"));
        StaffMember stylist2 = staff(salon2, "Nisha Rao", "Facials, brows, skin prep");
        staffRepository.save(stylist2);
        slotRepository.save(slot(salon2, stylist2, Instant.now().plus(5, ChronoUnit.HOURS), 40));
    }

    private Salon salon(String name, AppUser owner, String description, String address, String priceRange,
            String latitude, String longitude, String rating) {
        Salon salon = new Salon();
        salon.setOwner(owner);
        salon.setName(name);
        salon.setDescription(description);
        salon.setAddress(address);
        salon.setPriceRange(priceRange);
        salon.setLatitude(new BigDecimal(latitude));
        salon.setLongitude(new BigDecimal(longitude));
        salon.setRating(new BigDecimal(rating));
        salon.setVerified(true);
        salon.setCoverPhotoUrl("https://images.unsplash.com/photo-1560066984-138dadb4c035");
        return salon;
    }

    private ServiceItem service(Salon salon, String name, String description, String price, int minutes, String category) {
        ServiceItem service = new ServiceItem();
        service.setSalon(salon);
        service.setName(name);
        service.setDescription(description);
        service.setPrice(new BigDecimal(price));
        service.setDurationMinutes(minutes);
        service.setCategory(category);
        return service;
    }

    private StaffMember staff(Salon salon, String name, String specialties) {
        StaffMember staff = new StaffMember();
        staff.setSalon(salon);
        staff.setName(name);
        staff.setBio("Senior stylist for the SalonOS demo.");
        staff.setSpecialties(specialties);
        staff.setPhotoUrl("https://images.unsplash.com/photo-1494790108377-be9c29b29330");
        return staff;
    }

    private Slot slot(Salon salon, StaffMember stylist, Instant startsAt, int minutes) {
        Slot slot = new Slot();
        slot.setSalon(salon);
        slot.setStylist(stylist);
        slot.setStartsAt(startsAt);
        slot.setEndsAt(startsAt.plus(minutes, ChronoUnit.MINUTES));
        return slot;
    }
}
