package com.salonos.config;

import java.util.UUID;

public record CurrentUser(UUID id, String email, String role) {
}
