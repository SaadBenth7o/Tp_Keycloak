package com.example.tpkeycloak.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/app")
public class TestController {

    /**
     * Public endpoint - no authentication required
     */
    @GetMapping("/public")
    public Map<String, String> getPublic() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Bienvenue! Ceci est un endpoint public.");
        response.put("status", "accessible sans authentification");
        return response;
    }

    /**
     * USER role required endpoint
     */
    @GetMapping("/msg")
    @PreAuthorize("hasAnyAuthority('USER')")
    public String getMessage() {
        return "Bienvenue dans le monde de la sécurité avancée!";
    }

    /**
     * ADMIN role required endpoint
     */
    @GetMapping("/info")
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public String getInfo() {
        return "Bienvenue à l'authentification via Keycloak - Accès ADMIN";
    }

    /**
     * Returns current user information from JWT token
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Map<String, Object> getCurrentUser(Authentication authentication) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("username", authentication.getName());
        userInfo.put("authorities", authentication.getAuthorities());

        if (authentication.getPrincipal() instanceof Jwt jwt) {
            userInfo.put("email", jwt.getClaim("email"));
            userInfo.put("name", jwt.getClaim("name"));
        }

        return userInfo;
    }
}
