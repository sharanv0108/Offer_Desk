package com.offerdesk.offer_desk.config;

import com.offerdesk.offer_desk.admin.AdminRole;
import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.admin.AdminUserRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.seed-enabled:true}")
    private boolean seedEnabled;

    @Value("${app.admin.default-email:admin@offerdesk.local}")
    private String defaultEmail;

    @Value("${app.admin.default-password:Admin@12345}")
    private String defaultPassword;

    @Value("${app.admin.default-full-name:Offer Desk Admin}")
    private String defaultFullName;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedEnabled) {
            log.info("Default admin seeding is disabled");
            return;
        }

        if (adminUserRepository.count() > 0) {
            log.info("Admin accounts already exist; skipping default admin seed");
            return;
        }

        if (defaultPassword == null || defaultPassword.length() < 8) {
            log.warn(
                    "Default admin was not created because app.admin.default-password is missing"
                            + " or shorter than 8 characters");
            return;
        }

        AdminUser admin =
                AdminUser.builder()
                        .email(defaultEmail.trim().toLowerCase(Locale.ROOT))
                        .passwordHash(passwordEncoder.encode(defaultPassword))
                        .fullName(defaultFullName)
                        .role(AdminRole.ADMIN)
                        .enabled(true)
                        .build();

        adminUserRepository.save(admin);
        log.warn(
                "Created development admin account '{}'. Change its password before deploying.",
                admin.getEmail());
    }
}
