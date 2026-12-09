package com.offerdesk.offer_desk.admin;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminUserService {

    private final AdminUserRepository adminUserRepository;

    @Value("${app.security.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.security.lock-duration-minutes:15}")
    private long lockDurationMinutes;

    @Transactional(readOnly = true)
    public Optional<AdminUser> findByEmail(String email) {
        return adminUserRepository.findByEmailIgnoreCase(email);
    }

    /**
     * Records a failed password attempt and locks the account after the configured
     * number of failures. Accounts that do not exist are ignored so the login
     * response stays identical for unknown emails.
     */
    @Transactional
    public void recordFailedLogin(String email) {
        adminUserRepository.findByEmailIgnoreCase(email).ifPresent(admin -> {
            int attempts = admin.getFailedLoginAttempts() + 1;
            admin.setFailedLoginAttempts(attempts);

            if (attempts >= maxFailedAttempts) {
                Instant lockedUntil = Instant.now().plus(Duration.ofMinutes(lockDurationMinutes));
                admin.setLockedUntil(lockedUntil);
                admin.setFailedLoginAttempts(0);
                log.warn(
                        "Admin account '{}' locked until {} after {} failed login attempts",
                        admin.getEmail(),
                        lockedUntil,
                        attempts);
            }

            adminUserRepository.save(admin);
        });
    }

    @Transactional
    public AdminUser recordSuccessfulLogin(Long adminId) {
        AdminUser admin = adminUserRepository
                .findById(adminId)
                .orElseThrow(() -> new IllegalStateException("Admin account no longer exists"));

        admin.setFailedLoginAttempts(0);
        admin.setLockedUntil(null);
        admin.setLastLoginAt(Instant.now());
        return adminUserRepository.save(admin);
    }
}
