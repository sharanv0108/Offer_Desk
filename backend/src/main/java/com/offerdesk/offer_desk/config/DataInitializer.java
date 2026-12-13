package com.offerdesk.offer_desk.config;

import com.offerdesk.offer_desk.admin.domain.AdminRole;
import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.students.domain.StudentProfile;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.repository.StudentProfileRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import java.math.BigDecimal;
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

    static final String SEED_STUDENT_NAME = "TEST STUDENT";
    static final String SEED_STUDENT_ID = "TEST001";
    static final String SEED_REGISTER_NUMBER = "000000000001";
    static final String SEED_STUDENT_EMAIL = "test.student@example.com";
    static final String SEED_DEPARTMENT = "CSE";
    static final BigDecimal SEED_CGPA = new BigDecimal("8.50");
    static final String SEED_PHONE = "9000000000";
    static final String SEED_RESUME_URL = "https://example.com/test-resume.pdf";

    private final AdminUserRepository adminUserRepository;
    private final StudentUserRepository studentUserRepository;
    private final StudentProfileRepository studentProfileRepository;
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
        log.warn("Created development admin account. Change its password before deploying.");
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

        if (adminUserRepository.findByUsernameIgnoreCase(username).isPresent()) {
            log.warn(
                    "Default student was not created because the configured username is already"
                            + " used by an admin account");
            return;
        }

        StudentUser student = studentUserRepository.findByUsernameIgnoreCase(username).orElse(null);
        if (student == null) {
            student =
                    studentUserRepository.save(
                            StudentUser.builder()
                                    .username(username)
                                    .password(passwordEncoder.encode(studentPassword))
                                    .build());
            log.warn(
                    "Created development student account. Change its password before deploying.");
        } else if (!passwordEncoder.matches(studentPassword, student.getPassword())) {
            student.setPassword(passwordEncoder.encode(studentPassword));
            student = studentUserRepository.save(student);
            log.warn("Reset development student account password from configured seed.");
        } else {
            log.info("Default student account already exists");
        }

        ensureSeedStudentProfile(student);
    }

    private void ensureSeedStudentProfile(StudentUser student) {
        StudentProfile profile =
                studentProfileRepository
                        .findByStudentUserId(student.getId())
                        .orElseGet(
                                () -> {
                                    StudentProfile created = new StudentProfile();
                                    created.setStudentUser(student);
                                    return created;
                                });

        boolean creating = profile.getId() == null;
        boolean rollTakenByOther =
                creating
                        ? studentProfileRepository.existsByStudentIdIgnoreCase(SEED_STUDENT_ID)
                        : studentProfileRepository.existsByStudentIdIgnoreCaseAndIdNot(
                                SEED_STUDENT_ID, profile.getId());
        boolean registerTakenByOther =
                creating
                        ? studentProfileRepository.existsByRegisterNumberIgnoreCase(
                                SEED_REGISTER_NUMBER)
                        : studentProfileRepository.existsByRegisterNumberIgnoreCaseAndIdNot(
                                SEED_REGISTER_NUMBER, profile.getId());
        boolean emailTakenByOther =
                creating
                        ? studentProfileRepository.existsByStudentEmailIgnoreCase(SEED_STUDENT_EMAIL)
                        : studentProfileRepository.existsByStudentEmailIgnoreCaseAndIdNot(
                                SEED_STUDENT_EMAIL, profile.getId());

        if (rollTakenByOther || registerTakenByOther || emailTakenByOther) {
            log.warn(
                    "Skipped seed student profile because seed identifiers are already used by"
                            + " another account");
            return;
        }

        profile.setStudentName(SEED_STUDENT_NAME);
        profile.setStudentId(SEED_STUDENT_ID);
        profile.setRegisterNumber(SEED_REGISTER_NUMBER);
        profile.setStudentEmail(SEED_STUDENT_EMAIL);
        profile.setDepartment(SEED_DEPARTMENT);
        profile.setCgpa(SEED_CGPA);
        profile.setPhone(SEED_PHONE);
        profile.setResumeUrl(SEED_RESUME_URL);
        studentProfileRepository.save(profile);

        if (creating) {
            log.warn("Created development student profile for the seeded student account.");
        }
    }
}
