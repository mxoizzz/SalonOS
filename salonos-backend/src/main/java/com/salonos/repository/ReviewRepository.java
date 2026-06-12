package com.salonos.repository;

import com.salonos.entity.Review;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findBySalonIdOrderByCreatedAtDesc(UUID salonId);
}
