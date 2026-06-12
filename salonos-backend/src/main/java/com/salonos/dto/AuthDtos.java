package com.salonos.dto;

import com.salonos.domain.enums.BeautyPassTier;
import com.salonos.domain.enums.UserRole;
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
