package com.salonos.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SupabaseJwtInterceptor implements HandlerInterceptor {
    public static final String CURRENT_USER_ATTRIBUTE = "currentUser";

    private static final Set<String> PUBLIC_GET_PREFIXES = Set.of(
            "/salons/nearby",
            "/salons/trending",
            "/salons/search",
            "/salons/",
            "/flash-deals/nearby",
            "/reviews/salon/",
            "/salon-images/salon/",
            "/health");

    private final ObjectMapper objectMapper;
    private final String jwtSecret;

    public SupabaseJwtInterceptor(@Value("${salonos.supabase.jwt-secret:}") String jwtSecret) {
        this.objectMapper = new ObjectMapper();
        this.jwtSecret = jwtSecret == null ? "" : jwtSecret.trim();
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || isPublic(request)) {
            return true;
        }

        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing Bearer token");
            return false;
        }

        try {
            request.setAttribute(CURRENT_USER_ATTRIBUTE, parseToken(auth.substring(7)));
            return true;
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, ex.getMessage());
            return false;
        }
    }

    private boolean isPublic(HttpServletRequest request) {
        String path = request.getRequestURI().replaceFirst("^" + request.getContextPath(), "");
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            return PUBLIC_GET_PREFIXES.stream().anyMatch(path::startsWith);
        }
        return "/auth/register".equals(path);
    }

    private CurrentUser parseToken(String token) {
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid JWT format");
        }

        if (!jwtSecret.isBlank() && !isSignatureValid(parts)) {
            throw new IllegalArgumentException("Invalid JWT signature");
        }

        try {
            JsonNode payload = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            UUID id = UUID.fromString(payload.path("sub").asText());
            String email = payload.path("email").asText("");
            String role = payload.path("user_metadata").path("role").asText(payload.path("role").asText("customer"));
            return new CurrentUser(id, email, role);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid JWT payload");
        }
    }

    private boolean isSignatureValid(String[] parts) {
        if (parts.length != 3) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal((parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8));
            String expected = Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
            return expected.equals(parts[2]);
        } catch (Exception ex) {
            return false;
        }
    }
}
