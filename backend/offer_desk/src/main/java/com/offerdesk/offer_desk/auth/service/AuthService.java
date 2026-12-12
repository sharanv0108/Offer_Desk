package com.offerdesk.offer_desk.auth.service;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.service.AdminUserService;
import com.offerdesk.offer_desk.auth.dto.request.LoginRequest;
import com.offerdesk.offer_desk.auth.dto.response.AdminProfileResponse;
import com.offerdesk.offer_desk.auth.dto.response.AuthResponse;
import com.offerdesk.offer_desk.auth.domain.RefreshToken;
import com.offerdesk.offer_desk.security.JwtService;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.service.StudentService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AdminUserService adminUserService;
    private final StudentService studentService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    // Wrong credentials make authenticate() throw BadCredentialsException -> 401
    public AuthResponse login(LoginRequest request) {
        String normalizedUsername = request.username().trim().toLowerCase(Locale.ROOT);
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                normalizedUsername, request.password()));
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        return tokensFor(username);
    }

    // Swap a valid refresh token for a new access token + a new refresh token.
    // The old refresh token is deleted, so each one can only be used once.
    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        RefreshToken oldToken = refreshTokenService.verify(rawRefreshToken);
        refreshTokenService.delete(oldToken);
        if (oldToken.getAdminUser() != null && oldToken.getStudentUser() == null) {
            return tokenFor(oldToken.getAdminUser());
        }
        if (oldToken.getStudentUser() != null && oldToken.getAdminUser() == null) {
            return tokenFor(oldToken.getStudentUser());
        }
        throw unauthorized();
    }

    // Deletes the refresh token, so it can no longer be used to get new access tokens
    public void logout(String rawRefreshToken) {
        refreshTokenService.deleteByToken(rawRefreshToken);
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

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
    }
}
