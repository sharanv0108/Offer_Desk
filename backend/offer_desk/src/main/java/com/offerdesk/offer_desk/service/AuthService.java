package com.offerdesk.offer_desk.service;

import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.service.AdminUserService;
import com.offerdesk.offer_desk.entity.RefreshToken;
import com.offerdesk.offer_desk.repository.RefreshTokenRepository;
import com.offerdesk.offer_desk.dto.response.AdminProfileResponse;
import com.offerdesk.offer_desk.dto.response.AuthResponse;
import com.offerdesk.offer_desk.dto.request.LoginRequest;
import com.offerdesk.offer_desk.security.AdminUserDetails;
import com.offerdesk.offer_desk.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AdminUserService adminUserService;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.auth.refresh-token-days:7}")
    private long refreshTokenDays;

    public AuthResponse login(LoginRequest request) {
        String username = request.username().trim().toLowerCase(Locale.ROOT);
        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(username, request.password()));
            AdminUser admin = ((AdminUserDetails) authentication.getPrincipal()).getAdminUser();
            return createTokens(admin);
        } catch (AuthenticationException exception) {
            throw unauthorized();
        }
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        RefreshToken stored =
                refreshTokenRepository
                        .findByTokenHashForUpdate(hash(rawRefreshToken))
                        .filter(token -> token.getRevokedAt() == null)
                        .filter(token -> token.getExpiresAt().isAfter(Instant.now()))
                        .orElseThrow(this::unauthorized);

        stored.setRevokedAt(Instant.now());
        return createTokens(stored.getAdminUser());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenRepository
                .findByTokenHashForUpdate(hash(rawRefreshToken))
                .filter(token -> token.getRevokedAt() == null)
                .ifPresent(token -> token.setRevokedAt(Instant.now()));
    }

    @Transactional(readOnly = true)
    public AdminProfileResponse currentAdmin(String username) {
        AdminUser admin =
                adminUserService
                        .findByUsername(username)
                        .orElseThrow(this::unauthorized);
        return AdminProfileResponse.from(admin);
    }

    private AuthResponse createTokens(AdminUser admin) {
        String accessToken = jwtService.generateToken(admin);
        String refreshToken = generateRefreshToken();
        refreshTokenRepository.save(
                new RefreshToken(
                        admin,
                        hash(refreshToken),
                        Instant.now().plus(Duration.ofDays(refreshTokenDays))));
        return AuthResponse.bearer(
                accessToken,
                refreshToken,
                jwtService.getExpirationSeconds(),
                AdminProfileResponse.from(admin));
    }

    private String generateRefreshToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private String hash(String token) {
        try {
            byte[] digest =
                    MessageDigest.getInstance("SHA-256")
                            .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
    }
}
