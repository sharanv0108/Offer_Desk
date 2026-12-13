package com.offerdesk.offer_desk.auth.service;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.service.AdminUserService;
import com.offerdesk.offer_desk.auth.dto.request.LoginRequest;
import com.offerdesk.offer_desk.auth.dto.response.AdminProfileResponse;
import com.offerdesk.offer_desk.auth.dto.response.AuthResponse;
import com.offerdesk.offer_desk.auth.domain.RefreshToken;
import com.offerdesk.offer_desk.common.exception.UnauthorizedException;
import com.offerdesk.offer_desk.logging.AuditEvent;
import com.offerdesk.offer_desk.logging.AuditLogger;
import com.offerdesk.offer_desk.logging.AuditOutcome;
import com.offerdesk.offer_desk.logging.AuditReason;
import com.offerdesk.offer_desk.logging.AuditRole;
import com.offerdesk.offer_desk.security.JwtService;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.service.StudentService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AdminUserService adminUserService;
    private final StudentService studentService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuditLogger auditLogger;

    // Wrong credentials make authenticate() throw BadCredentialsException -> 401
    public AuthResponse login(LoginRequest request) {
        String normalizedUsername = request.username().trim().toLowerCase(Locale.ROOT);
        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    normalizedUsername, request.password()));
            String username = ((UserDetails) authentication.getPrincipal()).getUsername();
            AuthResponse response = tokensFor(username);
            if (response.admin() != null) {
                auditLogger.record(
                        AuditEvent.LOGIN,
                        AuditOutcome.SUCCESS,
                        response.admin().id(),
                        AuditRole.ADMIN,
                        null,
                        null,
                        null,
                        null,
                        null);
            } else if (response.student() != null) {
                auditLogger.record(
                        AuditEvent.LOGIN,
                        AuditOutcome.SUCCESS,
                        response.student().id(),
                        AuditRole.STUDENT,
                        null,
                        null,
                        null,
                        null,
                        null);
            }
            return response;
        } catch (BadCredentialsException exception) {
            auditLogger.record(
                    AuditEvent.LOGIN,
                    AuditOutcome.FAILURE,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    AuditReason.INVALID_CREDENTIALS);
            throw exception;
        }
    }

    // Swap a valid refresh token for a new access token + a new refresh token.
    // The old refresh token is deleted, so each one can only be used once.
    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        try {
            RefreshToken oldToken = refreshTokenService.verify(rawRefreshToken);
            Long actorId = null;
            AuditRole role = null;
            if (oldToken.getAdminUser() != null && oldToken.getStudentUser() == null) {
                actorId = oldToken.getAdminUser().getId();
                role = AuditRole.ADMIN;
            } else if (oldToken.getStudentUser() != null && oldToken.getAdminUser() == null) {
                actorId = oldToken.getStudentUser().getId();
                role = AuditRole.STUDENT;
            }
            refreshTokenService.delete(oldToken);
            AuthResponse response;
            if (role == AuditRole.ADMIN) {
                response = tokenFor(oldToken.getAdminUser());
            } else if (role == AuditRole.STUDENT) {
                response = tokenFor(oldToken.getStudentUser());
            } else {
                throw unauthorized();
            }
            auditLogger.successAfterCommit(
                    AuditEvent.TOKEN_REFRESH, actorId, role, null, null, null, null);
            return response;
        } catch (UnauthorizedException exception) {
            AuditReason reason =
                    exception.getMessage() != null
                                    && exception.getMessage().toLowerCase(Locale.ROOT).contains("expired")
                            ? AuditReason.EXPIRED_REFRESH_TOKEN
                            : AuditReason.INVALID_REFRESH_TOKEN;
            auditLogger.record(
                    AuditEvent.TOKEN_REFRESH,
                    AuditOutcome.FAILURE,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    reason);
            throw exception;
        }
    }

    // Deletes the refresh token, so it can no longer be used to get new access tokens
    public void logout(String rawRefreshToken) {
        RefreshTokenService.RevocationResult result =
                refreshTokenService.revokeByToken(rawRefreshToken);
        if (result.revoked()) {
            auditLogger.successAfterCommit(
                    AuditEvent.LOGOUT, result.actorId(), result.role(), null, null, null, null);
        } else {
            auditLogger.record(
                    AuditEvent.LOGOUT,
                    AuditOutcome.NO_OP,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    AuditReason.TOKEN_NOT_FOUND);
        }
    }

    @Transactional(readOnly = true)
    public AdminProfileResponse currentAdmin(String username) {
        AdminUser admin = adminUserService.findByUsername(username).orElseThrow(this::unauthorized);
        return AdminProfileResponse.from(admin);
    }

    private AuthResponse tokenFor(AdminUser admin) {
        return AuthResponse.bearer(
                jwtService.generateToken(admin.getUsername()),
                refreshTokenService.create(admin).getToken(),
                jwtService.getExpirationSeconds(),
                AdminProfileResponse.from(admin));
    }

    private AuthResponse tokensFor(String username) {
        return adminUserService
                .findByUsername(username)
                .<AuthResponse>map(this::tokenFor)
                .orElseGet(
                        () ->
                                studentService
                                        .findStudentByUsername(username)
                                        .map(this::tokenFor)
                                        .orElseThrow(this::unauthorized));
    }

    private AuthResponse tokenFor(StudentUser student) {
        return AuthResponse.bearerForStudent(
                jwtService.generateToken(student.getUsername()),
                refreshTokenService.create(student).getToken(),
                jwtService.getExpirationSeconds(),
                studentService.account(student.getUsername()));
    }

    private UnauthorizedException unauthorized() {
        return new UnauthorizedException("Invalid username or password");
    }
}
