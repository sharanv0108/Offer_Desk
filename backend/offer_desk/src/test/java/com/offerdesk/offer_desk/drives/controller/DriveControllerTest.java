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
import com.offerdesk.offer_desk.support.TestData;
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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DriveControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AdminUserRepository adminUserRepository;
    @Autowired private CompanyDriveRepository companyDriveRepository;
    @Autowired private DriveApplicationRepository driveApplicationRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private AdminUser admin;

    @BeforeEach
    void setUp() {
        driveApplicationRepository.deleteAll();
        companyDriveRepository.deleteAll();
        adminUserRepository.deleteAll();
        admin =
                adminUserRepository.save(
                        TestData.admin().password(passwordEncoder.encode(TestData.PASSWORD)).build());
    }

    @Test
    void adminCanCurateApplicantsAndPublishOnlyFinalizedNames() throws Exception {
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

        mockMvc.perform(
                        post("/api/companies/" + companyId + "/applications")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(studentApplication("Alex Rivera", "alex@college.edu", "S100")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentEmail").value("alex@college.edu"));

        mockMvc.perform(
                        post("/api/companies/" + companyId + "/applications")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(studentApplication("Alex Rivera", "ALEX@college.edu", "S200")))
                .andExpect(status().isConflict());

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

        mockMvc.perform(
                        post("/api/companies/" + companyId + "/applications")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(studentApplication("Morgan Chen", "morgan@college.edu", "S300")))
                .andExpect(status().isCreated());

        mockMvc.perform(
                        post("/api/admin/companies/" + companyId + "/finalize")
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.finalized").value(true));

        mockMvc.perform(get("/api/companies/" + companyId + "/finalized-applicants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Morgan Chen"))
                .andExpect(jsonPath("$[0].department").value("Computer Science"))
                .andExpect(jsonPath("$[0].studentEmail").doesNotExist())
                .andExpect(jsonPath("$[0].studentId").doesNotExist())
                .andExpect(jsonPath("$[0].cgpa").doesNotExist());

        mockMvc.perform(
                        post("/api/companies/" + companyId + "/applications")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(studentApplication("Taylor Park", "taylor@college.edu", "S400")))
                .andExpect(status().isConflict());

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

        mockMvc.perform(
                        post("/api/companies/" + companyId + "/applications")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(studentApplication("Jamie Lee", "jamie@college.edu", "S500")
                                        .replace("Computer Science", "Mechanical Engineering")))
                .andExpect(status().isUnprocessableEntity());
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
                  "eligibleDepartments":["Computer Science","Information Technology"],
                  "eligibilityCriteria":["No active backlogs","Graduating in 2026"]
                }
                """
                .formatted(LocalDate.now().plusDays(10));
    }

    private String studentApplication(String name, String email, String studentId) {
        return """
                {
                  "studentName":"%s",
                  "studentEmail":"%s",
                  "studentId":"%s",
                  "department":"Computer Science",
                  "cgpa":8.2,
                  "phone":"9876501234",
                  "resumeUrl":"https://example.com/resumes/student.pdf"
                }
                """
                .formatted(name, email, studentId);
    }

    private String bearer() {
        return "Bearer " + jwtService.generateToken(admin.getUsername());
    }
}
