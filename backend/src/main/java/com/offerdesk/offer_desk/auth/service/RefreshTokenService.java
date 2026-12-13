package com.offerdesk.offer_desk.auth.service;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.auth.domain.RefreshToken;
import com.offerdesk.offer_desk.auth.repository.RefreshTokenRepository;
import com.offerdesk.offer_desk.common.exception.UnauthorizedException;
import com.offerdesk.offer_desk.logging.AuditRole;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Everything about the refresh token table: create, check, delete
@Service
public class RefreshTokenService {

    public record RevocationResult(boolean revoked, Long actorId, AuditRole role) {}

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshExpirationMs;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${app.jwt.refresh-expiration-ms:604800000}") long refreshExpirationMs) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @Transactional
    public RefreshToken create(AdminUser admin) {
        RefreshToken refreshToken =
                RefreshToken.builder()
                        .token(UUID.randomUUID().toString())
                        .adminUser(admin)
                        .expiryDate(Instant.now().plusMillis(refreshExpirationMs))
                        .build();
        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public RefreshToken create(StudentUser student) {
        RefreshToken refreshToken =
                RefreshToken.builder()
                        .token(UUID.randomUUID().toString())
                        .studentUser(student)
                        .expiryDate(Instant.now().plusMillis(refreshExpirationMs))
                        .build();
        return refreshTokenRepository.save(refreshToken);
    }

    // Returns the token row if it exists and is not expired, otherwise 401
    @Transactional
    public RefreshToken verify(String token) {
        RefreshToken refreshToken =
                refreshTokenRepository
                        .findByTokenForUpdate(token)
                        .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh token expired, please log in again");
        }
        return refreshToken;
    }

    @Transactional
    public void delete(RefreshToken refreshToken) {
        refreshTokenRepository.delete(refreshToken);
    }

    // Used by logout. Distinguishes an actual revocation from a no-op without changing HTTP semantics.
    @Transactional
    public RevocationResult revokeByToken(String token) {
        Optional<RefreshToken> existing = refreshTokenRepository.findByToken(token);
        if (existing.isEmpty()) {
            return new RevocationResult(false, null, null);
        }

        RefreshToken refreshToken = existing.get();
        Long actorId = null;
        AuditRole role = null;
        if (refreshToken.getAdminUser() != null) {
            actorId = refreshToken.getAdminUser().getId();
            role = AuditRole.ADMIN;
        } else if (refreshToken.getStudentUser() != null) {
            actorId = refreshToken.getStudentUser().getId();
            role = AuditRole.STUDENT;
        }

        long deleted = refreshTokenRepository.deleteByToken(token);
        return new RevocationResult(deleted > 0, actorId, role);
    }
}
