package com.salonos.service;

import com.salonos.config.CurrentUser;
import com.salonos.entity.AppUser;
import com.salonos.entity.enums.UserRole;
import com.salonos.dto.AuthDtos.RegisterRequest;
import com.salonos.repository.AppUserRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AppUserRepository userRepository;

    public AuthService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public AppUser register(RegisterRequest request) {
        UUID id = request.id() == null ? UUID.randomUUID() : request.id();
        AppUser user = userRepository.findById(id).orElseGet(AppUser::new);
        user.setId(id);
        user.setEmail(request.email());
        user.setFullName(request.fullName());
        user.setPhone(request.phone());
        user.setRole(request.role() == null ? UserRole.CUSTOMER : request.role());
        return userRepository.save(user);
    }

    @Transactional
    public AppUser syncFromToken(CurrentUser currentUser) {
        return userRepository.findById(currentUser.id()).orElseGet(() -> {
            AppUser user = new AppUser();
            user.setId(currentUser.id());
            user.setEmail(currentUser.email());
            user.setRole(parseRole(currentUser.role()));
            return userRepository.save(user);
        });
    }

    private UserRole parseRole(String role) {
        try {
            return UserRole.valueOf(role.toUpperCase());
        } catch (Exception ignored) {
            return UserRole.CUSTOMER;
        }
    }
}
