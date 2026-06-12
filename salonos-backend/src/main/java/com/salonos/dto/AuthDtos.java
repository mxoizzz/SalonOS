package com.salonos.dto;

import com.salonos.entity.enums.BeautyPassTier;
import com.salonos.entity.enums.UserRole;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record RegisterRequest(UUID id, String email, String fullName, String phone, UserRole role) {
    }

    public record UserResponse(UUID id, String email, String fullName, String phone, UserRole role,
            BeautyPassTier beautypassTier, Integer loyaltyPoints) {
    }
}
