package com.salonos.repository;

import com.salonos.entity.Appointment;
import com.salonos.entity.enums.AppointmentStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    List<Appointment> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    List<Appointment> findBySalonIdOrderByCreatedAtDesc(UUID salonId);

    List<Appointment> findBySalonIdAndCustomerIdOrderByCreatedAtDesc(UUID salonId, UUID customerId);

    long countBySalonIdAndStatusAndCreatedAtBetween(UUID salonId, AppointmentStatus status, Instant start, Instant end);

    @Query("select coalesce(sum(a.totalAmount), 0) from Appointment a where a.salon.id = :salonId and a.status <> 'CANCELLED' and a.createdAt between :start and :end")
    java.math.BigDecimal revenueBetween(@Param("salonId") UUID salonId, @Param("start") Instant start, @Param("end") Instant end);

    @Query("select a.customer.id, count(a), coalesce(sum(a.totalAmount), 0), max(a.createdAt) from Appointment a where a.salon.id = :salonId group by a.customer.id")
    List<Object[]> customerRollups(@Param("salonId") UUID salonId);

    @Query("select a.service.name, coalesce(sum(a.totalAmount), 0), count(a) from Appointment a where a.salon.id = :salonId and a.status <> 'CANCELLED' group by a.service.name order by coalesce(sum(a.totalAmount), 0) desc")
    List<Object[]> revenueByService(@Param("salonId") UUID salonId);

    @Query("select a.stylist.name, coalesce(sum(a.totalAmount), 0), count(a) from Appointment a where a.salon.id = :salonId and a.status <> 'CANCELLED' and a.stylist is not null group by a.stylist.name order by coalesce(sum(a.totalAmount), 0) desc")
    List<Object[]> revenueByStylist(@Param("salonId") UUID salonId);
}
