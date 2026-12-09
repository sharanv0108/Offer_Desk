package com.offerdesk.offer_desk.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.admin.AdminUserRepository;
import com.offerdesk.offer_desk.auth.security.JwtService;
import com.offerdesk.offer_desk.support.TestData;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
class AuthControllerTest {

    private static final String EMAIL = TestData.EMAIL;
    private static final String PASSWORD = TestData.PASSWORD;
    private static final String AUTH = HttpHeaders.AUTHORIZATION;
    private static final String WRONG_PASSWORD = "WrongPassword@1";
    private static final String WRONG_SECRET = "wrong-secret-for-tests-must-be-at-least-32-chars";

    @Autowired private MockMvc mockMvc;

    @Autowired private AdminUserRepository adminUserRepository;

    @Autowired private PasswordEncoder passwordEncoder;

    @Autowired private JwtService jwtService;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.issuer}")
    private String jwtIssuer;

    private AdminUser admin;

    @BeforeEach
    void setUp() {
        adminUserRepository.deleteAll();
        admin =
                adminUserRepository.save(
                        TestData.admin().passwordHash(passwordEncoder.encode(PASSWORD)).build());
    }

    // ------------------------------------------------------------------
    // Login: happy path and normalization
    // ------------------------------------------------------------------

    @Test
    void loginReturnsTokenAndAdminProfile() throws Exception {
        login(EMAIL, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.admin.id").value(admin.getId()))
                .andExpect(jsonPath("$.admin.email").value(EMAIL))
                .andExpect(jsonPath("$.admin.fullName").value(TestData.FULL_NAME))
                .andExpect(jsonPath("$.admin.role").value("ADMIN"))
                .andExpect(jsonPath("$.admin.lastLoginAt").isNotEmpty());
    }

    @Test
    void loginIsCaseInsensitiveForEmail() throws Exception {
        login("ADMIN@OFFERDESK.LOCAL", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.admin.email").value(EMAIL));
    }

    @Test
    void loginUpdatesLastLoginAt() throws Exception {
        Instant before = Instant.now();

        login(EMAIL, PASSWORD).andExpect(status().isOk());

        AdminUser refreshed = adminUserRepository.findByEmailIgnoreCase(EMAIL).orElseThrow();
        assertThat(refreshed.getLastLoginAt()).isNotNull().isAfter(before.minusSeconds(1));
    }

    // ------------------------------------------------------------------
    // Login: generic failures (no account enumeration)
    // ------------------------------------------------------------------

    @Test
    void loginWithWrongPasswordReturnsGenericUnauthorized() throws Exception {
        login(EMAIL, WRONG_PASSWORD)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.detail").value("Invalid email or password"))
                .andExpect(jsonPath("$.accessToken").doesNotExist());
    }

    @Test
    void loginWithUnknownEmailReturnsSameGenericUnauthorized() throws Exception {
        login("missing@offerdesk.local", PASSWORD)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }

    @Test
    void disabledAccountReturnsGenericUnauthorized() throws Exception {
        admin.setEnabled(false);
        adminUserRepository.save(admin);

        login(EMAIL, PASSWORD)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"))
                .andExpect(jsonPath("$.accessToken").doesNotExist());
    }

    @Test
    void lockedAccountRejectsCorrectPassword() throws Exception {
        admin.setLockedUntil(Instant.now().plusSeconds(15 * 60));
        adminUserRepository.save(admin);

        login(EMAIL, PASSWORD)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }

    @Test
    void unknownEmailDoesNotCreateAccountOrLock() throws Exception {
        long before = adminUserRepository.count();

        login("missing@offerdesk.local", PASSWORD).andExpect(status().isUnauthorized());

        assertThat(adminUserRepository.count()).isEqualTo(before);
        assertThat(adminUserRepository.findByEmailIgnoreCase("missing@offerdesk.local")).isEmpty();
    }

    // ------------------------------------------------------------------
    // Lockout lifecycle
    // ------------------------------------------------------------------

    @Test
    void accountIsLockedAfterFiveFailedAttempts() throws Exception {
        for (int attempt = 1; attempt <= 5; attempt++) {
            login(EMAIL, WRONG_PASSWORD).andExpect(status().isUnauthorized());
        }

        AdminUser lockedAdmin = adminUserRepository.findByEmailIgnoreCase(EMAIL).orElseThrow();
        assertThat(lockedAdmin.getLockedUntil()).isAfter(Instant.now());
        assertThat(lockedAdmin.getFailedLoginAttempts()).isZero();

        login(EMAIL, PASSWORD)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }

    @Test
    void successfulLoginResetsFailedAttempts() throws Exception {
        login(EMAIL, WRONG_PASSWORD).andExpect(status().isUnauthorized());

        login(EMAIL, PASSWORD).andExpect(status().isOk());

        AdminUser refreshed = adminUserRepository.findByEmailIgnoreCase(EMAIL).orElseThrow();
        assertThat(refreshed.getFailedLoginAttempts()).isZero();
        assertThat(refreshed.getLockedUntil()).isNull();
    }

    @Test
    void expiredLockAllowsLoginAndClearsState() throws Exception {
        admin.setFailedLoginAttempts(3);
        admin.setLockedUntil(Instant.now().minusSeconds(60));
        adminUserRepository.save(admin);

        login(EMAIL, PASSWORD).andExpect(status().isOk());

        AdminUser refreshed = adminUserRepository.findByEmailIgnoreCase(EMAIL).orElseThrow();
        assertThat(refreshed.getFailedLoginAttempts()).isZero();
        assertThat(refreshed.getLockedUntil()).isNull();
        assertThat(refreshed.getLastLoginAt()).isNotNull();
    }

    // ------------------------------------------------------------------
    // Login: request validation
    // ------------------------------------------------------------------

    @Test
    void loginRejectsInvalidRequestBody() throws Exception {
        postLogin("{\"email\":\"not-an-email\",\"password\":\"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.errors.email").isNotEmpty())
                .andExpect(jsonPath("$.errors.password").isNotEmpty());
    }

    @Test
    void loginRejectsMissingFields() throws Exception {
        postLogin("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").isNotEmpty())
                .andExpect(jsonPath("$.errors.password").isNotEmpty());
    }

    @Test
    void loginRejectsMalformedJson() throws Exception {
        postLogin("{not-json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("Request body is missing or malformed"));
    }

    @Test
    void loginRejectsEmptyBody() throws Exception {
        postLogin("")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Request body is missing or malformed"));
    }

    @Test
    void loginRejectsOverlongEmail() throws Exception {
        String longEmail = "a@" + "b".repeat(160) + ".com";

        login(longEmail, PASSWORD)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").isNotEmpty());
    }

    @Test
    void loginRejectsOverlongPassword() throws Exception {
        login(EMAIL, "p".repeat(73))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").isNotEmpty());
    }

    @Test
    void loginRejectsUnsupportedContentType() throws Exception {
        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.TEXT_PLAIN)
                                .content("email=x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.title").value("Unsupported Media Type"));
    }

    @Test
    void wrongMethodOnLoginReturnsMethodNotAllowed() throws Exception {
        mockMvc.perform(get("/api/auth/login").header(AUTH, bearer()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.title").value("Method Not Allowed"));
    }

    // ------------------------------------------------------------------
    // /me and token validation
    // ------------------------------------------------------------------

    @Test
    void meReturnsCurrentAdminWithValidToken() throws Exception {
        mockMvc.perform(get("/api/auth/me").header(AUTH, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.fullName").value(TestData.FULL_NAME))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void meReturnsUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Authentication is required"));
    }

    @Test
    void invalidAuthorizationHeadersAreRejected() throws Exception {
        String valid = jwtService.generateToken(admin);
        String wrongSecret =
                new JwtService(WRONG_SECRET, 60, jwtIssuer).generateToken(admin);
        String expired = new JwtService(jwtSecret, -1, jwtIssuer).generateToken(admin);

        List<String> headers =
                List.of(
                        "Bearer " + tampered(valid),
                        "Bearer " + wrongSecret,
                        "Bearer " + expired,
                        "Bearer garbage",
                        "Bearer ",
                        "Bearer",
                        "bearer " + valid,
                        "Token " + valid,
                        "Basic "
                                + Base64.getEncoder()
                                        .encodeToString(
                                                "user:pass".getBytes(StandardCharsets.UTF_8)));

        for (String headerValue : headers) {
            MvcResult result =
                    mockMvc.perform(
                                    get("/api/auth/me")
                                            .header(HttpHeaders.AUTHORIZATION, headerValue))
                            .andReturn();
            assertThat(result.getResponse().getStatus())
                    .as("Authorization header '%s'", headerValue)
                    .isEqualTo(401);
        }
    }

    @Test
    void tokensForDeletedAdminAreRejected() throws Exception {
        String token = jwtService.generateToken(admin);
        adminUserRepository.delete(admin);

        mockMvc.perform(get("/api/auth/me").header(AUTH, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokensForDisabledAdminAreRejected() throws Exception {
        String token = jwtService.generateToken(admin);
        admin.setEnabled(false);
        adminUserRepository.save(admin);

        mockMvc.perform(get("/api/auth/me").header(AUTH, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokensForLockedAdminAreRejected() throws Exception {
        String token = jwtService.generateToken(admin);
        admin.setLockedUntil(Instant.now().plusSeconds(15 * 60));
        adminUserRepository.save(admin);

        mockMvc.perform(get("/api/auth/me").header(AUTH, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    // ------------------------------------------------------------------
    // Logout
    // ------------------------------------------------------------------

    @Test
    void logoutReturnsNoContent() throws Exception {
        mockMvc.perform(post("/api/auth/logout").header(AUTH, bearer()))
                .andExpect(status().isNoContent());
    }

    @Test
    void logoutRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/auth/logout")).andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/logout").header(AUTH, "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenRemainsValidAfterLogout() throws Exception {
        String token = jwtService.generateToken(admin);

        mockMvc.perform(post("/api/auth/logout").header(AUTH, "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/auth/me").header(AUTH, "Bearer " + token))
                .andExpect(status().isOk());
    }

    // ------------------------------------------------------------------
    // Response hygiene and statelessness
    // ------------------------------------------------------------------

    @Test
    void responsesNeverExposePasswordHash() throws Exception {
        login(EMAIL, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.admin.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.admin.password").doesNotExist());

        mockMvc.perform(get("/api/auth/me").header(AUTH, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void unauthorizedResponseHasNoStoreCacheControl() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(header().exists(HttpHeaders.CONTENT_TYPE));
    }

    @Test
    void securityIsStateless() throws Exception {
        MvcResult result = login(EMAIL, PASSWORD).andExpect(status().isOk()).andReturn();

        assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE)).isNull();
        assertThat(result.getResponse().getCookies()).isEmpty();
        assertThat(result.getRequest().getSession(false)).isNull();
    }

    // ------------------------------------------------------------------
    // Routing and authentication boundaries
    // ------------------------------------------------------------------

    @Test
    void unknownRouteRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/does-not-exist")).andExpect(status().isUnauthorized());
    }

    @Test
    void unknownRouteWithTokenReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/does-not-exist").header(AUTH, bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"));
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestData.loginBody(email, password)));
    }

    private ResultActions postLogin(String body) throws Exception {
        return mockMvc.perform(
                post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String bearer() {
        return "Bearer " + jwtService.generateToken(admin);
    }

    private String tampered(String token) {
        int index = token.length() - 5;
        char current = token.charAt(index);
        char replacement = current == 'A' ? 'B' : 'A';
        return token.substring(0, index) + replacement + token.substring(index + 1);
    }
}
