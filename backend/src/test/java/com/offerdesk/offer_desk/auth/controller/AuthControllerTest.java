package com.offerdesk.offer_desk.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.security.JwtService;
import com.offerdesk.offer_desk.support.TestData;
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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AdminUserRepository adminUserRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private AdminUser admin;

    @BeforeEach
    void setUp() {
        adminUserRepository.deleteAll();
        admin =
                adminUserRepository.save(
                        TestData.admin().password(passwordEncoder.encode(TestData.PASSWORD)).build());
    }

    @Test
    void loginReturnsMinimalAdminAndBothTokensWithoutCookiesOrSessions() throws Exception {
        MvcResult result =
                login(TestData.USERNAME, TestData.PASSWORD)
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.accessToken").isNotEmpty())
                        .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                        .andExpect(jsonPath("$.tokenType").value("Bearer"))
                        .andExpect(jsonPath("$.expiresIn").value(3600))
                        .andExpect(jsonPath("$.admin.id").value(admin.getId()))
                        .andExpect(jsonPath("$.admin.username").value(TestData.USERNAME))
                        .andExpect(jsonPath("$.admin.role").value("ADMIN"))
                        .andExpect(jsonPath("$.admin.email").doesNotExist())
                        .andExpect(jsonPath("$.admin.fullName").doesNotExist())
                        .andExpect(jsonPath("$.admin.password").doesNotExist())
                        .andReturn();

        assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE)).isNull();
        assertThat(result.getResponse().getCookies()).isEmpty();
        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    void loginUsernameIsCaseInsensitive() throws Exception {
        login("PLACEMENT.ADMIN", TestData.PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.admin.username").value(TestData.USERNAME));
    }

    @Test
    void invalidCredentialsUseSameUnauthorizedResponse() throws Exception {
        login(TestData.USERNAME, "WrongPassword@1")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid username or password"));

        login("unknown.user", TestData.PASSWORD)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid username or password"));
    }

    @Test
    void loginRequiresUsernameAndPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").isNotEmpty())
                .andExpect(jsonPath("$.errors.password").isNotEmpty());
    }

    @Test
    void currentAdminRequiresJwtAndReturnsOnlyMinimalProfile() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(TestData.USERNAME))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void refreshRotatesTokenAndRejectsReuseWithoutCookies() throws Exception {
        String original = refreshToken(login(TestData.USERNAME, TestData.PASSWORD).andReturn());
        MvcResult refreshed =
                refresh(original)
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.accessToken").isNotEmpty())
                        .andReturn();
        String rotated = refreshToken(refreshed);

        assertThat(rotated).isNotEqualTo(original);
        assertThat(refreshed.getResponse().getHeader(HttpHeaders.SET_COOKIE)).isNull();
        assertThat(refreshed.getRequest().getSession(false)).isNull();
        refresh(original).andExpect(status().isUnauthorized());
        refresh(rotated).andExpect(status().isOk());
    }

    @Test
    void logoutRevokesRefreshToken() throws Exception {
        String refreshToken = refreshToken(login(TestData.USERNAME, TestData.PASSWORD).andReturn());
        mockMvc.perform(
                        post("/api/auth/logout")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(refreshRequest(refreshToken)))
                .andExpect(status().isNoContent());

        refresh(refreshToken).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidBearerTokenCannotAccessAdminProfile() throws Exception {
        List<String> invalidHeaders =
                List.of("Bearer invalid", "bearer " + jwtService.generateToken(admin.getUsername()));
        for (String value : invalidHeaders) {
            mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, value))
                    .andExpect(status().isUnauthorized());
        }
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
                        .content(refreshRequest(token)));
    }

    private String refreshRequest(String token) {
        return "{\"refreshToken\":\"" + token + "\"}";
    }

    private String refreshToken(MvcResult result) throws Exception {
        return com.jayway.jsonpath.JsonPath.read(
                result.getResponse().getContentAsString(), "$.refreshToken");
    }

    private String bearer() {
        return "Bearer " + jwtService.generateToken(admin.getUsername());
    }
}
