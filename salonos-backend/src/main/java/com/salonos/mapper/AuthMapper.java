package com.salonos.mapper;

import com.salonos.domain.AppUser;
import com.salonos.dto.AuthDtos.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {
    public UserResponse toResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getPhone(),
                user.getRole(), user.getBeautypassTier(), user.getLoyaltyPoints());
    }
}
