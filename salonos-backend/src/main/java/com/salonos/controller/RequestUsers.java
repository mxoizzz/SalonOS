package com.salonos.controller;

import com.salonos.config.CurrentUser;
import com.salonos.config.SupabaseJwtInterceptor;
import jakarta.servlet.http.HttpServletRequest;

final class RequestUsers {
    private RequestUsers() {
    }

    static CurrentUser currentUser(HttpServletRequest request) {
        return (CurrentUser) request.getAttribute(SupabaseJwtInterceptor.CURRENT_USER_ATTRIBUTE);
    }
}
