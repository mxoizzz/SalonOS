package com.salonos.mapper;

import com.salonos.entity.Salon;
import com.salonos.entity.SalonImage;
import com.salonos.entity.ServiceItem;
import com.salonos.entity.Slot;
import com.salonos.entity.StaffMember;
import com.salonos.dto.ManagementDtos.SalonImageResponse;
import com.salonos.dto.ManagementDtos.ServiceManagementResponse;
import com.salonos.dto.ManagementDtos.SlotManagementResponse;
import com.salonos.dto.ManagementDtos.StaffManagementResponse;
import com.salonos.dto.SalonDtos.SalonSummary;
import com.salonos.dto.SalonDtos.ServiceResponse;
import com.salonos.dto.SalonDtos.SlotResponse;
import com.salonos.dto.SalonDtos.StaffResponse;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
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

    public ServiceManagementResponse toServiceManagementResponse(ServiceItem service) {
        return new ServiceManagementResponse(service.getId(), service.getSalon().getId(), service.getName(),
                service.getDescription(), service.getPrice(), service.getDurationMinutes(), service.getCategory(),
                parseIds(service.getAssignedStylistIds()), service.getActive());
    }

    public StaffResponse toStaffResponse(StaffMember staff) {
        return new StaffResponse(staff.getId(), staff.getName(), staff.getPhotoUrl(), staff.getBio(),
                staff.getSpecialties());
    }

    public StaffManagementResponse toStaffManagementResponse(StaffMember staff) {
        return new StaffManagementResponse(staff.getId(), staff.getSalon().getId(), staff.getName(),
                staff.getPhotoUrl(), staff.getBio(), staff.getSpecialties(), staff.getWeeklyAvailability(),
                staff.getTimeOffNotes(), staff.getActive());
    }

    public SlotResponse toSlotResponse(Slot slot) {
        return new SlotResponse(slot.getId(), slot.getStylist() == null ? null : slot.getStylist().getId(),
                slot.getStartsAt(), slot.getEndsAt());
    }

    public SlotManagementResponse toSlotManagementResponse(Slot slot) {
        return new SlotManagementResponse(slot.getId(), slot.getSalon().getId(),
                slot.getStylist() == null ? null : slot.getStylist().getId(), slot.getStartsAt(), slot.getEndsAt(),
                slot.getBooked(), slot.getActive());
    }

    public SalonImageResponse toImageResponse(SalonImage image) {
        return new SalonImageResponse(image.getId(), image.getSalon().getId(), image.getImageUrl(),
                image.getCaption(), image.getSortOrder());
    }

    private List<UUID> parseIds(String ids) {
        if (ids == null || ids.isBlank()) {
            return List.of();
        }
        return Arrays.stream(ids.split(",")).filter(value -> !value.isBlank()).map(UUID::fromString).toList();
    }
}
