package com.salonos.mapper;

import com.salonos.dto.ManagementDtos.ReviewResponse;
import com.salonos.entity.Review;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {
    public ReviewResponse toResponse(Review review) {
        return new ReviewResponse(review.getId(), review.getSalon().getId(), review.getCustomer().getId(),
                review.getCustomer().getFullName(), review.getRating(), review.getComment(), review.getCreatedAt());
    }
}
