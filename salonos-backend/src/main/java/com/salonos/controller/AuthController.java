package com.salonos.controller;

import com.salonos.dto.AuthDtos.RegisterRequest;
import com.salonos.dto.AuthDtos.UserResponse;
import com.salonos.mapper.AuthMapper;
import com.salonos.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    private final AuthMapper mapper;

    public AuthController(AuthService authService, AuthMapper mapper) {
        this.authService = authService;
        this.mapper = mapper;
    }

    @PostMapping("/register")
    UserResponse register(@RequestBody RegisterRequest request) {
        return mapper.toResponse(authService.register(request));
    }

    @GetMapping("/me")
    UserResponse me(HttpServletRequest request) {
        return mapper.toResponse(authService.syncFromToken(RequestUsers.currentUser(request)));
    }
}
