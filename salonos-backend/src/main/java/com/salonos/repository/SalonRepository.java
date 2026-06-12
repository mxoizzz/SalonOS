package com.salonos.repository;

import com.salonos.entity.Salon;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SalonRepository extends JpaRepository<Salon, UUID> {
    List<Salon> findByActiveTrueOrderByRatingDesc();

    @Query("""
            select s from Salon s
            where s.active = true
              and (:query is null or lower(s.name) like lower(concat('%', :query, '%'))
                or lower(s.description) like lower(concat('%', :query, '%')))
              and (:minRating is null or s.rating >= :minRating)
              and (:priceRange is null or s.priceRange = :priceRange)
            order by s.rating desc
            """)
    List<Salon> search(@Param("query") String query,
            @Param("minRating") BigDecimal minRating,
            @Param("priceRange") String priceRange);
}
