package com.offerdesk.offer_desk.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.offerdesk.offer_desk.admin.AdminUserRepository;
import com.offerdesk.offer_desk.admin.AdminUserService;
import com.offerdesk.offer_desk.support.TestData;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock private AdminUserRepository adminUserRepository;

    @Test
    void findsAdminByUsername() {
        var admin = TestData.admin().build();
        when(adminUserRepository.findByUsernameIgnoreCase(TestData.USERNAME))
                .thenReturn(Optional.of(admin));

        assertThat(new AdminUserService(adminUserRepository).findByUsername(TestData.USERNAME))
                .contains(admin);
    }
}
