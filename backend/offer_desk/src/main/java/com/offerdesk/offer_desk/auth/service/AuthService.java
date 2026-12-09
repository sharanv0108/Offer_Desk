package com.offerdesk.offer_desk.auth.service;

import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.admin.AdminUserRepository;
import com.offerdesk.offer_desk.admin.AdminUserService;
import com.offerdesk.offer_desk.auth.dto.AdminProfileResponse;
import com.offerdesk.offer_desk.auth.dto.LoginRequest;
import com.offerdesk.offer_desk.auth.dto.LoginResponse;
import com.offerdesk.offer_desk.auth.exception.InvalidCredentialsException;
import com.offerdesk.offer_desk.auth.security.AdminUserDetails;
import com.offerdesk.offer_desk.auth.security.JwtService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AdminUserRepository adminUserRepository;
    private final AdminUserService adminUserService;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(email, request.password()));

            AdminUserDetails principal = (AdminUserDetails) authentication.getPrincipal();
            AdminUser admin = adminUserService.recordSuccessfulLogin(principal.getAdminUser().getId());
            String token = jwtService.generateToken(admin);

            return LoginResponse.bearer(
                    token, jwtService.getExpirationSeconds(), AdminProfileResponse.from(admin));
        } catch (BadCredentialsException ex) {
            adminUserService.recordFailedLogin(email);
            throw new InvalidCredentialsException();
        } catch (AuthenticationException ex) {
            // Disabled and locked accounts deliberately receive the same response as a
            // wrong password so the endpoint cannot be used to discover valid accounts.
            throw new InvalidCredentialsException();
        }
    }

    @Transactional(readOnly = true)
    public AdminProfileResponse currentAdmin(String email) {
        AdminUser admin =
                adminUserRepository
                        .findByEmailIgnoreCase(email)
                        .orElseThrow(InvalidCredentialsException::new);
        return AdminProfileResponse.from(admin);
    }
}
