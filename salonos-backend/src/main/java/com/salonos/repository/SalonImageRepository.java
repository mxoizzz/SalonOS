package com.salonos.repository;

import com.salonos.entity.SalonImage;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalonImageRepository extends JpaRepository<SalonImage, UUID> {
    List<SalonImage> findBySalonIdOrderBySortOrderAsc(UUID salonId);
}
