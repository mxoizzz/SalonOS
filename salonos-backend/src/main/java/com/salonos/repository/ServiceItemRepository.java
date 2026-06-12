package com.salonos.repository;

import com.salonos.entity.ServiceItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, UUID> {
    List<ServiceItem> findBySalonIdAndActiveTrue(UUID salonId);

    List<ServiceItem> findBySalonId(UUID salonId);
}
