package com.salonos.mapper;

import com.salonos.domain.Salon;
import com.salonos.domain.ServiceItem;
import com.salonos.domain.Slot;
import com.salonos.domain.StaffMember;
import com.salonos.dto.SalonDtos.SalonSummary;
import com.salonos.dto.SalonDtos.ServiceResponse;
import com.salonos.dto.SalonDtos.SlotResponse;
import com.salonos.dto.SalonDtos.StaffResponse;
import org.springframework.stereotype.Component;

@Component
public class SalonMapper {
    public SalonSummary toSummary(Salon salon, long availableSlots) {
        return new SalonSummary(salon.getId(), salon.getName(), salon.getDescription(), salon.getAddress(),
                salon.getLatitude(), salon.getLongitude(), salon.getRating(), salon.getPriceRange(),
                salon.getCoverPhotoUrl(), availableSlots);
    }

    public ServiceResponse toServiceResponse(ServiceItem service) {
        return new ServiceResponse(service.getId(), service.getName(), service.getDescription(), service.getPrice(),
                service.getDurationMinutes(), service.getCategory());
    }

    public StaffResponse toStaffResponse(StaffMember staff) {
        return new StaffResponse(staff.getId(), staff.getName(), staff.getPhotoUrl(), staff.getBio(),
                staff.getSpecialties());
    }

    public SlotResponse toSlotResponse(Slot slot) {
        return new SlotResponse(slot.getId(), slot.getStylist() == null ? null : slot.getStylist().getId(),
                slot.getStartsAt(), slot.getEndsAt());
    }
}
