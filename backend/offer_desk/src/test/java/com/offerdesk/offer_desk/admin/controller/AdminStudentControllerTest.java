package com.offerdesk.offer_desk.admin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.applications.domain.DriveApplication;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import com.offerdesk.offer_desk.security.JwtService;
import com.offerdesk.offer_desk.students.domain.StudentProfile;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.repository.StudentProfileRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import com.offerdesk.offer_desk.support.TestData;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminStudentControllerTest {

    private static final String DEFAULT_STUDENT_PASSWORD = "Student@12345";

    @Autowired private MockMvc mockMvc;
    @Autowired private AdminUserRepository adminUserRepository;
    @Autowired private StudentUserRepository studentUserRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private CompanyDriveRepository companyDriveRepository;
    @Autowired private DriveApplicationRepository driveApplicationRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private AdminUser admin;
    private String adminToken;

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
        adminToken = "Bearer " + jwtService.generateToken(admin.getUsername());
    }

    @Test
    void listsProfilesAndPendingAccounts() throws Exception {
        StudentUser complete =
                saveStudent("S101", "REG-S101", "Alex Rivera", "alex@college.edu");
        StudentUser pending =
                studentUserRepository.save(
                        StudentUser.builder()
                                .username("pending")
                                .password(passwordEncoder.encode(DEFAULT_STUDENT_PASSWORD))
                                .build());

        mockMvc.perform(get("/api/admin/students").header(HttpHeaders.AUTHORIZATION, adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(complete.getId()))
                .andExpect(jsonPath("$[0].studentId").value("S101"))
                .andExpect(jsonPath("$[0].registerNumber").value("REG-S101"))
                .andExpect(jsonPath("$[0].department").value("CSE"))
                .andExpect(jsonPath("$[1].id").value(pending.getId()))
                .andExpect(jsonPath("$[1].studentId").value(nullValue()))
                .andExpect(jsonPath("$[1].registerNumber").value(nullValue()));
    }

    @Test
    void createsLoginAndProfileStubThatTheStudentCanComplete() throws Exception {
        MvcResult created =
                createStudent("S200", "REG-S200")
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.id").isNumber())
                        .andExpect(jsonPath("$.studentId").value("S200"))
                        .andExpect(jsonPath("$.registerNumber").value("REG-S200"))
                        .andExpect(jsonPath("$.studentName").value(nullValue()))
                        .andReturn();

        Number studentUserId =
                JsonPath.read(created.getResponse().getContentAsString(), "$.id");
        StudentUser user =
                studentUserRepository.findById(studentUserId.longValue()).orElseThrow();
        assertThat(user.getUsername()).isEqualTo("s200");
        assertThat(passwordEncoder.matches("REG-S200", user.getPassword())).isTrue();
        assertThat(studentProfileRepository.findByStudentUserId(user.getId()))
                .get()
                .extracting(StudentProfile::getStudentId)
                .isEqualTo("S200");

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(TestData.loginBody("s200", "REG-S200")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.profileCreated").value(false));

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(TestData.loginBody("s200", DEFAULT_STUDENT_PASSWORD)))
                .andExpect(status().isUnauthorized());

        String studentToken = "Bearer " + jwtService.generateToken("s200");
        mockMvc.perform(
                        put("/api/student/profile")
                                .header(HttpHeaders.AUTHORIZATION, studentToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        profileBody(
                                                "Alex Rivera",
                                                "alex@college.edu",
                                                "S200",
                                                "REG-S200",
                                                "CSE",
                                                "8.20",
                                                "9876543210",
                                                "https://example.com/resume.pdf")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registerNumber").value("REG-S200"));
    }

    @Test
    void rejectsDuplicateRollRegisterAndUsername() throws Exception {
        createStudent("S300", "REG-S300").andExpect(status().isCreated());

        createStudent("S300", "REG-S301").andExpect(status().isConflict());
        createStudent("S301", "REG-S300").andExpect(status().isConflict());
        createStudent(TestData.USERNAME, "REG-ADMIN").andExpect(status().isConflict());
    }

    @Test
    void linksAnExistingAccountWithoutAProfile() throws Exception {
        StudentUser existing =
                studentUserRepository.save(
                        StudentUser.builder()
                                .username("s400")
                                .password(passwordEncoder.encode(DEFAULT_STUDENT_PASSWORD))
                                .build());

        createStudent("S400", "REG-S400")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(existing.getId()))
                .andExpect(jsonPath("$.studentId").value("S400"));

        assertThat(studentUserRepository.count()).isEqualTo(1);
        assertThat(studentProfileRepository.findByStudentUserId(existing.getId())).isPresent();

        StudentUser linked = studentUserRepository.findById(existing.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("REG-S400", linked.getPassword())).isTrue();

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(TestData.loginBody("s400", "REG-S400")))
                .andExpect(status().isOk());
    }

    @Test
    void updatingRegisterNumberUpdatesTheLoginPassword() throws Exception {
        StudentUser user = saveStudent("S600", "REG-S600", "Alex Rivera", "alex@college.edu");

        mockMvc.perform(
                        put("/api/admin/students/" + user.getId())
                                .header(HttpHeaders.AUTHORIZATION, adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        profileBody(
                                                "Alex Rivera",
                                                "alex@college.edu",
                                                "S600",
                                                "REG-S601",
                                                "CSE",
                                                "8.20",
                                                "9876543210",
                                                "https://example.com/resume.pdf")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registerNumber").value("REG-S601"));

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(TestData.loginBody("s600", "REG-S601")))
                .andExpect(status().isOk());
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(TestData.loginBody("s600", "REG-S600")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updatingRollNumberRenamesTheLoginUsername() throws Exception {
        createStudent("S700", "REG-S700").andExpect(status().isCreated());
        StudentUser user =
                studentUserRepository.findByUsernameIgnoreCase("s700").orElseThrow();

        mockMvc.perform(
                        put("/api/admin/students/" + user.getId())
                                .header(HttpHeaders.AUTHORIZATION, adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        profileBody(
                                                "Alex Rivera",
                                                "alex@college.edu",
                                                "S701",
                                                "REG-S700",
                                                "CSE",
                                                "8.20",
                                                "9876543210",
                                                "https://example.com/resume.pdf")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("S701"));

        StudentUser renamed = studentUserRepository.findById(user.getId()).orElseThrow();
        assertThat(renamed.getUsername()).isEqualTo("s701");

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(TestData.loginBody("s701", "REG-S700")))
                .andExpect(status().isOk());
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(TestData.loginBody("s700", "REG-S700")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updatingRollNumberRejectsUsernameCollisions() throws Exception {
        StudentUser user = saveStudent("S800", "REG-S800", "Alex Rivera", "alex@college.edu");
        saveStudent("S801", "REG-S801", "Morgan Chen", "morgan@college.edu");

        mockMvc.perform(
                        put("/api/admin/students/" + user.getId())
                                .header(HttpHeaders.AUTHORIZATION, adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        profileBody(
                                                "Alex Rivera",
                                                "alex@college.edu",
                                                "S801",
                                                "REG-S800",
                                                "CSE",
                                                "8.20",
                                                "9876543210",
                                                "https://example.com/resume.pdf")))
                .andExpect(status().isConflict());

        mockMvc.perform(
                        put("/api/admin/students/" + user.getId())
                                .header(HttpHeaders.AUTHORIZATION, adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        profileBody(
                                                "Alex Rivera",
                                                "alex@college.edu",
                                                TestData.USERNAME,
                                                "REG-S800",
                                                "CSE",
                                                "8.20",
                                                "9876543210",
                                                "https://example.com/resume.pdf")))
                .andExpect(status().isConflict());
    }

    @Test
    void updatesStudentAndOnlyOpenApplicationSnapshots() throws Exception {
        StudentUser user = saveStudent("S101", "REG-S101", "Old Name", "old@college.edu");
        CompanyDrive open = saveDrive(false);
        CompanyDrive finalized = saveDrive(true);
        DriveApplication openApplication = saveApplication(open, user);
        DriveApplication finalizedApplication = saveApplication(finalized, user);

        mockMvc.perform(
                        put("/api/admin/students/" + user.getId())
                                .header(HttpHeaders.AUTHORIZATION, adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        profileBody(
                                                "New Name",
                                                "new@college.edu",
                                                "S101",
                                                "REG-S101",
                                                "IT",
                                                "9.10",
                                                "9999999999",
                                                "https://example.com/new.pdf")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("NEW NAME"))
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.registerNumber").value("REG-S101"));

        DriveApplication updatedOpen =
                driveApplicationRepository.findById(openApplication.getId()).orElseThrow();
        DriveApplication updatedFinalized =
                driveApplicationRepository.findById(finalizedApplication.getId()).orElseThrow();

        assertThat(updatedOpen.getStudentName()).isEqualTo("NEW NAME");
        assertThat(updatedOpen.getStudentEmail()).isEqualTo("new@college.edu");
        assertThat(updatedOpen.getDepartment()).isEqualTo("IT");
        assertThat(updatedOpen.getCgpa()).isEqualByComparingTo("9.10");

        assertThat(updatedFinalized.getStudentName()).isEqualTo("Old Name");
        assertThat(updatedFinalized.getDepartment()).isEqualTo("CSE");
    }

    @Test
    void updateRejectsDepartmentsOutsideTheCatalog() throws Exception {
        StudentUser user = saveStudent("S102", "REG-S102", "Alex Rivera", "alex@college.edu");

        mockMvc.perform(
                        put("/api/admin/students/" + user.getId())
                                .header(HttpHeaders.AUTHORIZATION, adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        profileBody(
                                                "Alex Rivera",
                                                "alex@college.edu",
                                                "S102",
                                                "REG-S102",
                                                "Computer Science",
                                                "8.20",
                                                "9876543210",
                                                "https://example.com/resume.pdf")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void studentsCannotUseTheAdminStudentDirectory() throws Exception {
        StudentUser user = saveStudent("S500", "REG-S500", "Alex Rivera", "alex@college.edu");
        String studentToken = "Bearer " + jwtService.generateToken(user.getUsername());

        mockMvc.perform(
                        get("/api/admin/students")
                                .header(HttpHeaders.AUTHORIZATION, studentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(
                        post("/api/admin/students")
                                .header(HttpHeaders.AUTHORIZATION, studentToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"studentId\":\"S501\",\"registerNumber\":\"REG-S501\"}"))
                .andExpect(status().isForbidden());
    }

    private ResultActions createStudent(String studentId, String registerNumber) throws Exception {
        return mockMvc.perform(
                post("/api/admin/students")
                        .header(HttpHeaders.AUTHORIZATION, adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                "{\"studentId\":\"%s\",\"registerNumber\":\"%s\"}"
                                        .formatted(studentId, registerNumber)));
    }

    private StudentUser saveStudent(
            String studentId, String registerNumber, String name, String email) {
        StudentUser user =
                studentUserRepository.save(
                        StudentUser.builder()
                                .username(studentId.toLowerCase())
                                .password(passwordEncoder.encode(DEFAULT_STUDENT_PASSWORD))
                                .build());
        studentProfileRepository.save(
                StudentProfile.builder()
                        .studentUser(user)
                        .studentName(name)
                        .studentEmail(email)
                        .studentId(studentId)
                        .registerNumber(registerNumber)
                        .department("CSE")
                        .cgpa(new BigDecimal("8.20"))
                        .phone("9876543210")
                        .resumeUrl("https://example.com/resume.pdf")
                        .build());
        return user;
    }

    private CompanyDrive saveDrive(boolean finalized) {
        CompanyDrive drive = new CompanyDrive();
        drive.setCompanyName(finalized ? "Finalized Co" : "Open Co");
        drive.setRole("Engineer");
        drive.setDescription("Graduate role");
        drive.setLocation("Chennai");
        drive.setSalaryPackage("8 LPA");
        drive.setApplicationDeadline(LocalDate.now().plusDays(10));
        drive.setMinimumCgpa(new BigDecimal("7.00"));
        drive.setEligibleDepartments(new ArrayList<>(List.of("CSE", "IT")));
        drive.setEligibilityCriteria(new ArrayList<>(List.of("No active backlogs")));
        drive.setFinalized(finalized);
        if (finalized) {
            drive.setFinalizedAt(Instant.now());
        }
        return companyDriveRepository.save(drive);
    }

    private DriveApplication saveApplication(CompanyDrive drive, StudentUser user) {
        DriveApplication application = new DriveApplication();
        application.setCompanyDrive(drive);
        application.setStudentUser(user);
        application.setStudentName("Old Name");
        application.setStudentEmail("old@college.edu");
        application.setStudentId("S101");
        application.setRegisterNumber("REG-S101");
        application.setDepartment("CSE");
        application.setCgpa(new BigDecimal("8.20"));
        application.setPhone("9876543210");
        application.setResumeUrl("https://example.com/resume.pdf");
        return driveApplicationRepository.save(application);
    }

    private String profileBody(
            String studentName,
            String studentEmail,
            String studentId,
            String registerNumber,
            String department,
            String cgpa,
            String phone,
            String resumeUrl) {
        return """
                {
                  "studentName":"%s",
                  "studentEmail":"%s",
                  "studentId":"%s",
                  "registerNumber":"%s",
                  "department":"%s",
                  "cgpa":%s,
                  "phone":"%s",
                  "resumeUrl":"%s"
                }
                """
                .formatted(
                        studentName,
                        studentEmail,
                        studentId,
                        registerNumber,
                        department,
                        cgpa,
                        phone,
                        resumeUrl);
    }
}
