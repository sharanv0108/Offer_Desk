package com.offerdesk.offer_desk.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.jayway.jsonpath.JsonPath;
import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import com.offerdesk.offer_desk.security.JwtService;
import com.offerdesk.offer_desk.students.domain.StudentProfile;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.repository.StudentProfileRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import com.offerdesk.offer_desk.support.TestData;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuditLoggingIntegrationTest {

    private static final String STUDENT_USERNAME = "audit.student";
    private static final String STUDENT_PASSWORD = "Student@12345";

    @Autowired private MockMvc mockMvc;
    @Autowired private AdminUserRepository adminUserRepository;
    @Autowired private StudentUserRepository studentUserRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private CompanyDriveRepository companyDriveRepository;
    @Autowired private DriveApplicationRepository driveApplicationRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private final Logger auditLogger = (Logger) LoggerFactory.getLogger("offerdesk.audit");
    private ListAppender<ILoggingEvent> appender;
    private AdminUser admin;
    private StudentUser student;

    @BeforeEach
    void setUp() {
        driveApplicationRepository.deleteAll();
        companyDriveRepository.deleteAll();
        studentProfileRepository.deleteAll();
        studentUserRepository.deleteAll();
        adminUserRepository.deleteAll();

        admin =
                adminUserRepository.save(
                        TestData.admin().password(passwordEncoder.encode(TestData.PASSWORD)).build());
        student =
                studentUserRepository.save(
                        StudentUser.builder()
                                .username(STUDENT_USERNAME)
                                .password(passwordEncoder.encode(STUDENT_PASSWORD))
                                .build());
        studentProfileRepository.save(
                StudentProfile.builder()
                        .studentUser(student)
                        .studentName("AUDIT STUDENT")
                        .studentEmail("audit.student@college.edu")
                        .studentId("AUD001")
                        .registerNumber("REG-AUD001")
                        .department("CSE")
                        .cgpa(new BigDecimal("8.50"))
                        .phone("9000000001")
                        .resumeUrl("https://example.com/audit-resume.pdf")
                        .build());

        appender =
                new ListAppender<>() {
                    @Override
                    protected void append(ILoggingEvent event) {
                        event.prepareForDeferredProcessing();
                        super.append(event);
                    }
                };
        appender.start();
        auditLogger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        auditLogger.detachAppender(appender);
        appender.stop();
    }

    @Test
    void authenticationEventsAreAuditedSafely() throws Exception {
        login(TestData.USERNAME, TestData.PASSWORD).andExpect(status().isOk());
        assertThat(find("event=LOGIN", "role=ADMIN", "outcome=SUCCESS")).isPresent();

        login(STUDENT_USERNAME, STUDENT_PASSWORD).andExpect(status().isOk());
        assertThat(find("event=LOGIN", "role=STUDENT", "outcome=SUCCESS")).isPresent();

        login(TestData.USERNAME, "WrongPassword@1").andExpect(status().isUnauthorized());
        ILoggingEvent failure = find("event=LOGIN", "outcome=FAILURE").orElseThrow();
        assertThat(failure.getLevel()).isEqualTo(Level.WARN);
        assertThat(failure.getFormattedMessage()).contains("reason=INVALID_CREDENTIALS");
        assertThat(failure.getFormattedMessage()).doesNotContain(TestData.USERNAME);
        assertThat(failure.getFormattedMessage()).doesNotContain("WrongPassword");

        String refreshToken =
                JsonPath.read(
                        login(STUDENT_USERNAME, STUDENT_PASSWORD)
                                .andReturn()
                                .getResponse()
                                .getContentAsString(),
                        "$.refreshToken");
        refresh(refreshToken).andExpect(status().isOk());
        assertThat(find("event=TOKEN_REFRESH", "role=STUDENT", "outcome=SUCCESS")).isPresent();

        refresh("not-a-real-refresh-token").andExpect(status().isUnauthorized());
        assertThat(find("event=TOKEN_REFRESH", "reason=INVALID_REFRESH_TOKEN")).isPresent();

        String logoutToken =
                JsonPath.read(
                        login(STUDENT_USERNAME, STUDENT_PASSWORD)
                                .andReturn()
                                .getResponse()
                                .getContentAsString(),
                        "$.refreshToken");
        logout(logoutToken).andExpect(status().isNoContent());
        assertThat(find("event=LOGOUT", "role=STUDENT", "outcome=SUCCESS")).isPresent();
        assertThat(joinedAuditMessages()).doesNotContain(logoutToken);

        logout("already-gone-token").andExpect(status().isNoContent());
        assertThat(find("event=LOGOUT", "outcome=NO_OP", "reason=TOKEN_NOT_FOUND")).isPresent();
    }

    @Test
    void authorizationFailuresAreAuditedWithoutDuplicatesForRejectedJwt() throws Exception {
        mockMvc.perform(get("/api/admin/students")).andExpect(status().isUnauthorized());
        assertThat(find("event=AUTHENTICATION_REQUIRED", "reason=MISSING_AUTHENTICATION"))
                .isPresent();
        assertThat(count("event=JWT_REJECTED")).isZero();
        appender.list.clear();

        mockMvc.perform(
                        get("/api/admin/students")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
        assertThat(count("event=JWT_REJECTED")).isEqualTo(1);
        assertThat(count("event=AUTHENTICATION_REQUIRED")).isZero();
        appender.list.clear();

        mockMvc.perform(
                        get("/api/admin/students")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + jwtService.generateToken(STUDENT_USERNAME)))
                .andExpect(status().isForbidden());
        assertThat(find("event=ACCESS_DENIED", "reason=INSUFFICIENT_PERMISSIONS")).isPresent();

        mockMvc.perform(
                        get("/api/auth/me")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + jwtService.generateToken(STUDENT_USERNAME)))
                .andExpect(status().isForbidden());
        assertThat(count("event=ACCESS_DENIED")).isEqualTo(2);

        assertThat(joinedAuditMessages()).doesNotContain("invalid.jwt.token");
        assertThat(joinedAuditMessages()).doesNotContain("Bearer");
    }

    @Test
    void businessOperationsAndRejectionsAreAuditedWithoutSensitiveFields() throws Exception {
        String adminBearer = "Bearer " + jwtService.generateToken(admin.getUsername());
        String studentBearer = "Bearer " + jwtService.generateToken(student.getUsername());

        mockMvc.perform(
                        post("/api/admin/students")
                                .header(HttpHeaders.AUTHORIZATION, adminBearer)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {"studentId":"NEW001","registerNumber":"REG-NEW001"}
                                        """))
                .andExpect(status().isCreated());
        assertThat(find("event=STUDENT_ACCOUNT_CREATED", "outcome=SUCCESS")).isPresent();

        mockMvc.perform(
                        put("/api/student/profile")
                                .header(HttpHeaders.AUTHORIZATION, studentBearer)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(profileBody("AUDIT STUDENT", "audit.student@college.edu", "AUD001")))
                .andExpect(status().isOk());
        assertThat(find("event=STUDENT_PROFILE_UPDATED", "outcome=SUCCESS")).isPresent();

        MvcResult driveResult =
                mockMvc.perform(
                                post("/api/admin/companies")
                                        .header(HttpHeaders.AUTHORIZATION, adminBearer)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(companyRequest(7.5)))
                        .andExpect(status().isCreated())
                        .andReturn();
        long driveId =
                ((Number) JsonPath.read(driveResult.getResponse().getContentAsString(), "$.id"))
                        .longValue();
        assertThat(find("event=DRIVE_CREATED", "driveId=" + driveId, "outcome=SUCCESS")).isPresent();

        mockMvc.perform(
                        post("/api/student/companies/" + driveId + "/apply")
                                .header(HttpHeaders.AUTHORIZATION, studentBearer))
                .andExpect(status().isCreated());
        assertThat(find("event=APPLICATION_SUBMITTED", "driveId=" + driveId, "outcome=SUCCESS"))
                .isPresent();

        mockMvc.perform(
                        post("/api/student/companies/" + driveId + "/apply")
                                .header(HttpHeaders.AUTHORIZATION, studentBearer))
                .andExpect(status().isConflict());
        assertThat(find("event=APPLICATION_REJECTED", "reason=DUPLICATE_APPLICATION")).isPresent();

        long lowCgpaDrive =
                ((Number)
                                JsonPath.read(
                                        mockMvc.perform(
                                                        post("/api/admin/companies")
                                                                .header(
                                                                        HttpHeaders.AUTHORIZATION,
                                                                        adminBearer)
                                                                .contentType(MediaType.APPLICATION_JSON)
                                                                .content(companyRequest(9.9)))
                                                .andExpect(status().isCreated())
                                                .andReturn()
                                                .getResponse()
                                                .getContentAsString(),
                                        "$.id"))
                        .longValue();
        mockMvc.perform(
                        post("/api/student/companies/" + lowCgpaDrive + "/apply")
                                .header(HttpHeaders.AUTHORIZATION, studentBearer))
                .andExpect(status().isUnprocessableEntity());
        assertThat(find("event=APPLICATION_REJECTED", "reason=CGPA_INELIGIBLE")).isPresent();

        long applicationId = driveApplicationRepository.findAll().get(0).getId();
        mockMvc.perform(
                        delete(
                                        "/api/admin/companies/"
                                                + driveId
                                                + "/applications/"
                                                + applicationId)
                                .header(HttpHeaders.AUTHORIZATION, adminBearer))
                .andExpect(status().isNoContent());
        assertThat(find("event=APPLICATION_REMOVED", "applicationId=" + applicationId)).isPresent();

        mockMvc.perform(
                        post("/api/student/companies/" + driveId + "/apply")
                                .header(HttpHeaders.AUTHORIZATION, studentBearer))
                .andExpect(status().isCreated());
        mockMvc.perform(
                        post("/api/admin/companies/" + driveId + "/finalize")
                                .header(HttpHeaders.AUTHORIZATION, adminBearer))
                .andExpect(status().isOk());
        assertThat(find("event=DRIVE_FINALIZED", "driveId=" + driveId, "outcome=SUCCESS"))
                .isPresent();

        String messages = joinedAuditMessages();
        assertThat(messages).doesNotContain(STUDENT_PASSWORD);
        assertThat(messages).doesNotContain(TestData.PASSWORD);
        assertThat(messages).doesNotContain("audit.student@college.edu");
        assertThat(messages).doesNotContain("AUDIT STUDENT");
        assertThat(messages).doesNotContain("8.50");
        assertThat(messages).doesNotContain("https://example.com/audit-resume.pdf");
        assertThat(messages).doesNotContain(studentBearer);
        assertThat(messages).doesNotContain(adminBearer);
    }

    private org.springframework.test.web.servlet.ResultActions login(
            String username, String password) throws Exception {
        return mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestData.loginBody(username, password)));
    }

    private org.springframework.test.web.servlet.ResultActions refresh(String token)
            throws Exception {
        return mockMvc.perform(
                post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + token + "\"}"));
    }

    private org.springframework.test.web.servlet.ResultActions logout(String token)
            throws Exception {
        return mockMvc.perform(
                post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + token + "\"}"));
    }

    private String companyRequest(double minimumCgpa) {
        return """
                {
                  "companyName":"Audit Systems",
                  "role":"Engineer",
                  "description":"Audit drive",
                  "location":"Chennai",
                  "salaryPackage":"8 LPA",
                  "applicationDeadline":"%s",
                  "minimumCgpa":%s,
                  "eligibleDepartments":["CSE","IT"],
                  "eligibilityCriteria":["No active backlogs"]
                }
                """
                .formatted(LocalDate.now().plusDays(10), minimumCgpa);
    }

    private String profileBody(String name, String email, String studentId) {
        return """
                {
                  "studentName":"%s",
                  "studentEmail":"%s",
                  "studentId":"%s",
                  "registerNumber":"REG-%s",
                  "department":"CSE",
                  "cgpa":8.50,
                  "phone":"9000000001",
                  "resumeUrl":"https://example.com/audit-resume.pdf"
                }
                """
                .formatted(name, email, studentId, studentId);
    }

    private java.util.Optional<ILoggingEvent> find(String... fragments) {
        return appender.list.stream()
                .filter(
                        event -> {
                            String message = event.getFormattedMessage();
                            for (String fragment : fragments) {
                                if (!message.contains(fragment)) {
                                    return false;
                                }
                            }
                            return true;
                        })
                .findFirst();
    }

    private long count(String fragment) {
        return appender.list.stream()
                .filter(event -> event.getFormattedMessage().contains(fragment))
                .count();
    }

    private String joinedAuditMessages() {
        List<String> messages =
                appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
        return String.join("\n", messages);
    }
}
