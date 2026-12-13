package com.offerdesk.offer_desk.drives.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.security.JwtService;
import com.offerdesk.offer_desk.students.domain.StudentProfile;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.repository.StudentProfileRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import com.offerdesk.offer_desk.support.TestData;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
class DriveControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AdminUserRepository adminUserRepository;
    @Autowired private CompanyDriveRepository companyDriveRepository;
    @Autowired private DriveApplicationRepository driveApplicationRepository;
    @Autowired private StudentUserRepository studentUserRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private AdminUser admin;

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
    }

    @Test
    void adminCanCurateApplicantsAndPublishFinalizedStudents() throws Exception {
        mockMvc.perform(get("/api/companies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(
                        post("/api/admin/companies")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(companyRequest())
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyName").value("Northstar Systems"))
                .andExpect(jsonPath("$.finalized").value(false));

        Long companyId = companyDriveRepository.findAll().get(0).getId();
        mockMvc.perform(get("/api/admin/companies/" + companyId + "/applications"))
                .andExpect(status().isUnauthorized());

        String alex = student("Alex Rivera", "alex@college.edu", "S100", "CSE");
        apply(alex, companyId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentEmail").value("alex@college.edu"))
                .andExpect(jsonPath("$.registerNumber").value("REG-S100"));

        String alexAgain = student("Alex Rivera", "ALEX@college.edu", "S200", "CSE");
        apply(alexAgain, companyId).andExpect(status().isConflict());

        mockMvc.perform(get("/api/companies/" + companyId + "/finalized-applicants"))
                .andExpect(status().isConflict());

        MvcResult applications =
                mockMvc.perform(
                                get("/api/admin/companies/" + companyId + "/applications")
                                        .header(HttpHeaders.AUTHORIZATION, bearer()))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].studentId").value("S100"))
                        .andReturn();
        Number applicationId =
                com.jayway.jsonpath.JsonPath.read(
                        applications.getResponse().getContentAsString(), "$[0].id");

        mockMvc.perform(
                        delete(
                                        "/api/admin/companies/"
                                                + companyId
                                                + "/applications/"
                                                + applicationId.longValue())
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isNoContent());
        mockMvc.perform(
                        get("/api/admin/companies/" + companyId + "/applications")
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        String morgan = student("Morgan Chen", "morgan@college.edu", "S300", "CSE");
        apply(morgan, companyId).andExpect(status().isCreated());

        mockMvc.perform(
                        post("/api/admin/companies/" + companyId + "/finalize")
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.finalized").value(true));

        mockMvc.perform(get("/api/companies/" + companyId + "/finalized-applicants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("MORGAN CHEN"))
                .andExpect(jsonPath("$[0].registerNumber").value("REG-S300"))
                .andExpect(jsonPath("$[0].department").value("CSE"))
                .andExpect(jsonPath("$[0].studentEmail").doesNotExist())
                .andExpect(jsonPath("$[0].studentId").value("S300"))
                .andExpect(jsonPath("$[0].cgpa").doesNotExist());

        String taylor = student("Taylor Park", "taylor@college.edu", "S400", "CSE");
        apply(taylor, companyId).andExpect(status().isConflict());

        mockMvc.perform(
                        post("/api/admin/companies/" + companyId + "/finalize")
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isConflict());
    }

    @Test
    void applicationsMustMeetStructuredEligibility() throws Exception {
        mockMvc.perform(
                        post("/api/admin/companies")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(companyRequest())
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isCreated());
        Long companyId = companyDriveRepository.findAll().get(0).getId();

        String jamie = student("Jamie Lee", "jamie@college.edu", "S500", "Mech");
        apply(jamie, companyId).andExpect(status().isUnprocessableEntity());
    }

    private String companyRequest() {
        return """
                {
                  "companyName":"Northstar Systems",
                  "role":"Software Engineer",
                  "description":"Graduate engineering opportunity",
                  "location":"Chennai",
                  "salaryPackage":"8 LPA",
                  "applicationDeadline":"%s",
                  "minimumCgpa":7.5,
                  "eligibleDepartments":["CSE","IT"],
                  "eligibilityCriteria":["No active backlogs","Graduating in 2026"]
                }
                """
                .formatted(LocalDate.now().plusDays(10));
    }

    // Creates a student login + saved profile and returns that student's bearer token
    private String student(String name, String email, String studentId, String department) {
        StudentUser user =
                studentUserRepository.save(
                        StudentUser.builder()
                                .username(studentId.toLowerCase())
                                .password(passwordEncoder.encode(TestData.PASSWORD))
                                .build());
        studentProfileRepository.save(
                StudentProfile.builder()
                        .studentUser(user)
                        .studentName(name)
                        .studentEmail(email)
                        .studentId(studentId)
                        .registerNumber("REG-" + studentId)
                        .department(department)
                        .cgpa(new BigDecimal("8.20"))
                        .phone("9876543210")
                        .resumeUrl("https://example.com/resume.pdf")
                        .build());
        return "Bearer " + jwtService.generateToken(user.getUsername());
    }

    // The student clicks "Apply": no body, the saved profile is used
    private ResultActions apply(String studentBearer, Long companyId) throws Exception {
        return mockMvc.perform(
                post("/api/student/companies/" + companyId + "/apply")
                        .header(HttpHeaders.AUTHORIZATION, studentBearer));
    }

    private String bearer() {
        return "Bearer " + jwtService.generateToken(admin.getUsername());
    }
}
