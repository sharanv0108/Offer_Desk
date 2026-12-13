package com.offerdesk.offer_desk.admin.config;

import com.offerdesk.offer_desk.admin.domain.AdminRole;
import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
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
    private final StudentUserRepository studentUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.seed-enabled:true}")
    private boolean seedEnabled;

    @Value("${app.admin.default-username:admin}")
    private String defaultUsername;

    @Value("${app.admin.default-password:Admin@12345}")
    private String defaultPassword;

    @Value("${app.student.seed-enabled:true}")
    private boolean studentSeedEnabled;

    @Value("${app.student.default-username:student}")
    private String studentUsername;

    @Value("${app.student.default-password:Student@12345}")
    private String studentPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedAdmin();
        seedStudent();
    }

    private void seedAdmin() {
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
                        .username(defaultUsername.trim().toLowerCase(Locale.ROOT))
                        .password(passwordEncoder.encode(defaultPassword))
                        .role(AdminRole.ADMIN)
                        .build();

        adminUserRepository.save(admin);
        log.warn(
                "Created development admin account '{}'. Change its password before deploying.",
                admin.getUsername());
    }

    private void seedStudent() {
        if (!studentSeedEnabled) {
            log.info("Default student seeding is disabled");
            return;
        }

        if (studentPassword == null || studentPassword.length() < 8) {
            log.warn(
                    "Default student was not created because app.student.default-password is"
                            + " missing or shorter than 8 characters");
            return;
        }

        String username = studentUsername.trim().toLowerCase(Locale.ROOT);

        if (studentUserRepository.findByUsernameIgnoreCase(username).isPresent()) {
            log.info("Student account '{}' already exists; skipping default student seed", username);
            return;
        }

        StudentUser student =
                StudentUser.builder()
                        .username(username)
                        .password(passwordEncoder.encode(studentPassword))
                        .build();

        studentUserRepository.save(student);
        log.warn(
                "Created development student account '{}'. Change its password before deploying.",
                student.getUsername());
    }
}
