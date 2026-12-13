package com.offerdesk.offer_desk.students.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import com.offerdesk.offer_desk.security.JwtService;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.repository.StudentProfileRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import com.offerdesk.offer_desk.support.TestData;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
class StudentControllerTest {

    private static final String STUDENT_USERNAME = "s101";
    private static final String STUDENT_PASSWORD = "Student@123";

    @Autowired private MockMvc mockMvc;
    @Autowired private StudentUserRepository studentUserRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private AdminUserRepository adminUserRepository;
    @Autowired private CompanyDriveRepository companyDriveRepository;
    @Autowired private DriveApplicationRepository driveApplicationRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private String studentToken;

    @BeforeEach
    void setUp() {
        driveApplicationRepository.deleteAll();
        companyDriveRepository.deleteAll();
        studentProfileRepository.deleteAll();
        studentUserRepository.deleteAll();
        adminUserRepository.deleteAll();
        studentUserRepository.save(
                StudentUser.builder()
                        .username(STUDENT_USERNAME)
                        .password(passwordEncoder.encode(STUDENT_PASSWORD))
                        .build());
        studentToken = "Bearer " + jwtService.generateToken(STUDENT_USERNAME);
    }

    @Test
    void studentLogsInWithSqlLoadedCredentialsAndGetsStudentResponse() throws Exception {
        login(STUDENT_USERNAME, STUDENT_PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.student.username").value(STUDENT_USERNAME))
                .andExpect(jsonPath("$.student.role").value("STUDENT"))
                .andExpect(jsonPath("$.student.profileCreated").value(false))
                .andExpect(jsonPath("$.student.password").doesNotExist())
                .andExpect(jsonPath("$.refreshTokenHash").doesNotExist())
                .andExpect(jsonPath("$.admin").doesNotExist());

        login(STUDENT_USERNAME, "wrong-password").andExpect(status().isUnauthorized());
        login("not.in.database", STUDENT_PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void studentRefreshTokenGivesANewStudentLogin() throws Exception {
        String originalToken = refreshToken(login(STUDENT_USERNAME, STUDENT_PASSWORD).andReturn());
        MvcResult refreshed =
                refresh(originalToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.username").value(STUDENT_USERNAME))
                .andReturn();
        String rotatedToken = refreshToken(refreshed);

        org.assertj.core.api.Assertions.assertThat(rotatedToken).isNotEqualTo(originalToken);
        refresh(originalToken).andExpect(status().isUnauthorized());
        logout(rotatedToken).andExpect(status().isNoContent());
        refresh(rotatedToken).andExpect(status().isUnauthorized());
    }

    @Test
    void profileIsCreatedThenEdited() throws Exception {
        mockMvc.perform(get("/api/student/profile").header(HttpHeaders.AUTHORIZATION, studentToken))
                .andExpect(status().isNotFound());

        saveProfile("Alex Rivera", "Alex@College.edu", "8.20")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("ALEX RIVERA"))
                .andExpect(jsonPath("$.studentEmail").value("alex@college.edu"));

        mockMvc.perform(get("/api/student/me").header(HttpHeaders.AUTHORIZATION, studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileCreated").value(true));

        saveProfile("Alex R. Rivera", "alex@college.edu", "8.60")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("ALEX R. RIVERA"))
                .andExpect(jsonPath("$.cgpa").value(8.6));

        mockMvc.perform(get("/api/student/profile").header(HttpHeaders.AUTHORIZATION, studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("ALEX R. RIVERA"));
        org.assertj.core.api.Assertions.assertThat(studentProfileRepository.count()).isEqualTo(1);
    }

    @Test
    void invalidProfileIsRejected() throws Exception {
        saveProfile("", "not-an-email", "11.5")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.studentName").isNotEmpty())
                .andExpect(jsonPath("$.errors.studentEmail").isNotEmpty())
                .andExpect(jsonPath("$.errors.cgpa").isNotEmpty());
    }

    @Test
    void profileEmailAndRegisterNumberMustBeUnique() throws Exception {
        saveProfile("Alex Rivera", "alex@college.edu", "8.20")
                .andExpect(status().isOk());
        StudentUser otherStudent =
                studentUserRepository.save(
                        StudentUser.builder()
                                .username("s102")
                                .password(passwordEncoder.encode(STUDENT_PASSWORD))
                                .build());
        String otherToken = "Bearer " + jwtService.generateToken(otherStudent.getUsername());

        saveProfileAs(otherToken, "Morgan Chen", "alex@college.edu", "S102")
                .andExpect(status().isConflict());
        saveProfileAs(otherToken, "Morgan Chen", "morgan@college.edu", "S101")
                .andExpect(status().isConflict());
        saveProfileAs(otherToken, "Morgan Chen", "morgan@college.edu", "S103", "REG-S101", "8.20")
                .andExpect(status().isConflict());
    }

    @Test
    void profileRollAndRegisterNumberCannotBeChanged() throws Exception {
        saveProfile("Alex Rivera", "alex@college.edu", "8.20").andExpect(status().isOk());

        saveProfileAs(studentToken, "Alex Rivera", "alex@college.edu", "S999", "8.20")
                .andExpect(status().isBadRequest());
        saveProfileAs(studentToken, "Alex Rivera", "alex@college.edu", "S101", "REG-S999", "8.20")
                .andExpect(status().isBadRequest());

        saveProfileAs(studentToken, "Alex R. Rivera", "alex.rivera@college.edu", "S101", "REG-S101", "8.60")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("ALEX R. RIVERA"))
                .andExpect(jsonPath("$.department").value("CSE"))
                .andExpect(jsonPath("$.registerNumber").value("REG-S101"));
    }

    @Test
    void applyUsesTheSavedProfile() throws Exception {
        Long companyId = createDrive();

        // No profile yet
        apply(companyId).andExpect(status().isBadRequest());

        saveProfile("Alex Rivera", "alex@college.edu", "8.20").andExpect(status().isOk());

        apply(companyId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName").value("ALEX RIVERA"))
                .andExpect(jsonPath("$.studentEmail").value("alex@college.edu"))
                .andExpect(jsonPath("$.studentId").value("S101"))
                .andExpect(jsonPath("$.registerNumber").value("REG-S101"));

        // Applying twice to the same drive is refused
        apply(companyId).andExpect(status().isConflict());

        AdminUser admin = adminUserRepository.findByUsernameIgnoreCase("drive.admin").orElseThrow();
        mockMvc.perform(
                        post("/api/admin/companies/" + companyId + "/finalize")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + jwtService.generateToken(admin.getUsername())))
                .andExpect(status().isOk());
        apply(companyId).andExpect(status().isConflict());
    }

    @Test
    void applyChecksEligibilityFromTheProfile() throws Exception {
        Long companyId = createDrive();

        // CGPA 6.00 is below the drive's minimum of 7.5
        saveProfile("Alex Rivera", "alex@college.edu", "6.00").andExpect(status().isOk());

        apply(companyId).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void applyRejectsAnExpiredDrive() throws Exception {
        Long companyId = createDrive();
        var drive = companyDriveRepository.findById(companyId).orElseThrow();
        drive.setApplicationDeadline(LocalDate.now().minusDays(1));
        companyDriveRepository.save(drive);
        saveProfile("Alex Rivera", "alex@college.edu", "8.20").andExpect(status().isOk());

        apply(companyId).andExpect(status().isConflict());
    }

    @Test
    void visitorsCanViewDrivesButCannotApplyOrUseStudentPages() throws Exception {
        Long companyId = createDrive();

        mockMvc.perform(get("/api/companies")).andExpect(status().isOk());
        mockMvc.perform(get("/api/companies/" + companyId)).andExpect(status().isOk());

        mockMvc.perform(post("/api/student/companies/" + companyId + "/apply"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/student/profile")).andExpect(status().isUnauthorized());
        // The old public apply URL no longer exists for visitors
        mockMvc.perform(
                        post("/api/companies/" + companyId + "/applications")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(
                        post("/api/companies/" + companyId + "/applications")
                                .header(HttpHeaders.AUTHORIZATION, studentToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rolesAreKeptApart() throws Exception {
        AdminUser admin =
                adminUserRepository.save(
                        TestData.admin()
                                .password(passwordEncoder.encode(TestData.PASSWORD))
                                .build());
        String adminToken = "Bearer " + jwtService.generateToken(admin.getUsername());

        // Student cannot use admin pages
        mockMvc.perform(
                        get("/api/admin/companies")
                                .header(HttpHeaders.AUTHORIZATION, studentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, studentToken))
                .andExpect(status().isForbidden());

        // Admin cannot use student pages
        mockMvc.perform(get("/api/student/profile").header(HttpHeaders.AUTHORIZATION, adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminLoginResponseStillHasAdminBlock() throws Exception {
        adminUserRepository.save(
                TestData.admin().password(passwordEncoder.encode(TestData.PASSWORD)).build());

        login(TestData.USERNAME, TestData.PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.admin.role").value("ADMIN"))
                .andExpect(jsonPath("$.student").doesNotExist());
    }

    @Test
    void usernameSharedAcrossAccountTablesCannotAuthenticateAsEitherRole() throws Exception {
        adminUserRepository.save(
                TestData.admin()
                        .username(STUDENT_USERNAME)
                        .password(passwordEncoder.encode(STUDENT_PASSWORD))
                        .build());

        login(STUDENT_USERNAME, STUDENT_PASSWORD).andExpect(status().isUnauthorized());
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

    private String refreshToken(MvcResult result) throws Exception {
        return com.jayway.jsonpath.JsonPath.read(
                result.getResponse().getContentAsString(), "$.refreshToken");
    }

    private org.springframework.test.web.servlet.ResultActions saveProfile(
            String name, String email, String cgpa) throws Exception {
        return saveProfileAs(studentToken, name, email, "S101", cgpa);
    }

    private org.springframework.test.web.servlet.ResultActions saveProfileAs(
            String bearer, String name, String email, String studentId) throws Exception {
        return saveProfileAs(bearer, name, email, studentId, "8.20");
    }

    private org.springframework.test.web.servlet.ResultActions saveProfileAs(
            String bearer, String name, String email, String studentId, String cgpa)
            throws Exception {
        return saveProfileAs(bearer, name, email, studentId, "REG-" + studentId, cgpa);
    }

    private org.springframework.test.web.servlet.ResultActions saveProfileAs(
            String bearer,
            String name,
            String email,
            String studentId,
            String registerNumber,
            String cgpa)
            throws Exception {
        String body = """
                {
                  "studentName":"%s",
                  "studentEmail":"%s",
                  "studentId":"%s",
                  "registerNumber":"%s",
                  "department":"CSE",
                  "cgpa":%s,
                  "phone":"9876543210",
                  "resumeUrl":"https://example.com/resume.pdf"
                }
                """.formatted(name, email, studentId, registerNumber, cgpa);
        return mockMvc.perform(
                put("/api/student/profile")
                        .header(HttpHeaders.AUTHORIZATION, bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body));
    }

    private org.springframework.test.web.servlet.ResultActions apply(Long companyId)
            throws Exception {
        return mockMvc.perform(
                post("/api/student/companies/" + companyId + "/apply")
                        .header(HttpHeaders.AUTHORIZATION, studentToken));
    }

    // Creates a drive directly through the admin API
    private Long createDrive() throws Exception {
        AdminUser admin =
                adminUserRepository.save(
                        TestData.admin()
                                .username("drive.admin")
                                .password(passwordEncoder.encode(TestData.PASSWORD))
                                .build());
        String body =
                """
                {
                  "companyName":"Northstar Systems",
                  "role":"Software Engineer",
                  "description":"Graduate engineering opportunity",
                  "location":"Chennai",
                  "salaryPackage":"8 LPA",
                  "applicationDeadline":"%s",
                  "minimumCgpa":7.5,
                  "eligibleDepartments":["CSE","IT"],
                  "eligibilityCriteria":["No active backlogs"]
                }
                """
                        .formatted(LocalDate.now().plusDays(10));
        mockMvc.perform(
                        post("/api/admin/companies")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + jwtService.generateToken(admin.getUsername()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isCreated());
        return companyDriveRepository.findAll().get(0).getId();
    }
}
