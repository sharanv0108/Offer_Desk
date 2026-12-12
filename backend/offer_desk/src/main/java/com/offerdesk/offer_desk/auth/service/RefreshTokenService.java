package com.offerdesk.offer_desk.auth.service;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.auth.domain.RefreshToken;
import com.offerdesk.offer_desk.auth.repository.RefreshTokenRepository;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// Everything about the refresh token table: create, check, delete
@Service
public class RefreshTokenService {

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
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Refresh token expired, please log in again");
        }
        return refreshToken;
    }

    @Transactional
    public void delete(RefreshToken refreshToken) {
        refreshTokenRepository.delete(refreshToken);
    }

    // Used by logout. Does nothing if the token does not exist.
    @Transactional
    public void deleteByToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }
}
