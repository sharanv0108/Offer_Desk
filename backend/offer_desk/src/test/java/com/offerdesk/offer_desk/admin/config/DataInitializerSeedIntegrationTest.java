package com.offerdesk.offer_desk.admin.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.support.TestData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:offerdesk_seed;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
            "app.admin.seed-enabled=true",
            "app.admin.default-username=seed-admin",
            "app.admin.default-password=SeedAdmin@12345"
        })
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DataInitializerSeedIntegrationTest {

    private static final String SEED_USERNAME = "seed-admin";
    private static final String SEED_PASSWORD = "SeedAdmin@12345";

    @Autowired private AdminUserRepository adminUserRepository;

    @Autowired private PasswordEncoder passwordEncoder;

    @Autowired private MockMvc mockMvc;

    @Test
    void seedsDefaultAdminWhoCanLogIn() throws Exception {
        AdminUser seeded = adminUserRepository.findByUsernameIgnoreCase(SEED_USERNAME).orElseThrow();

        assertThat(seeded.getPassword()).isNotEqualTo(SEED_PASSWORD);
        assertThat(passwordEncoder.matches(SEED_PASSWORD, seeded.getPassword())).isTrue();

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(TestData.loginBody(SEED_USERNAME, SEED_PASSWORD)))
                .andExpect(status().isOk());
    }
}
