package com.offerdesk.offer_desk.auth.controller;

import com.offerdesk.offer_desk.auth.dto.AdminProfileResponse;
import com.offerdesk.offer_desk.auth.dto.LoginRequest;
import com.offerdesk.offer_desk.auth.dto.LoginResponse;
import com.offerdesk.offer_desk.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public AdminProfileResponse me(Authentication authentication) {
        return authService.currentAdmin(authentication.getName());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // JWTs are stateless: the client removes the token, so there is no server
        // session to invalidate in this first version.
        return ResponseEntity.noContent().build();
    }
}
