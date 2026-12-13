package com.offerdesk.offer_desk.auth.controller;

import com.offerdesk.offer_desk.auth.dto.response.AdminProfileResponse;
import com.offerdesk.offer_desk.auth.dto.response.AuthResponse;
import com.offerdesk.offer_desk.auth.dto.request.LoginRequest;
import com.offerdesk.offer_desk.auth.dto.request.RefreshTokenRequest;
import com.offerdesk.offer_desk.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('ADMIN')")
    public AdminProfileResponse me(Authentication authentication) {
        return authService.currentAdmin(authentication.getName());
    }
}
