package com.salonos.repository;

import com.salonos.domain.Appointment;
import com.salonos.domain.enums.AppointmentStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    List<Appointment> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    List<Appointment> findBySalonIdOrderByCreatedAtDesc(UUID salonId);

    long countBySalonIdAndStatusAndCreatedAtBetween(UUID salonId, AppointmentStatus status, Instant start, Instant end);

    @Query("select coalesce(sum(a.totalAmount), 0) from Appointment a where a.salon.id = :salonId and a.status <> 'CANCELLED' and a.createdAt between :start and :end")
    java.math.BigDecimal revenueBetween(@Param("salonId") UUID salonId, @Param("start") Instant start, @Param("end") Instant end);
}
