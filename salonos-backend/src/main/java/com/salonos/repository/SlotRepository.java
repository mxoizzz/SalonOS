package com.salonos.repository;

import com.salonos.domain.Slot;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SlotRepository extends JpaRepository<Slot, UUID> {
    List<Slot> findBySalonIdAndBookedFalseAndStartsAtAfterOrderByStartsAtAsc(UUID salonId, Instant after);
}
