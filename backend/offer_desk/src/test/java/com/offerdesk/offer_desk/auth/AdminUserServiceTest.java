package com.offerdesk.offer_desk.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.admin.AdminUserRepository;
import com.offerdesk.offer_desk.admin.AdminUserService;
import com.offerdesk.offer_desk.support.TestData;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock private AdminUserRepository adminUserRepository;

    private AdminUserService adminUserService;

    @BeforeEach
    void setUp() {
        adminUserService = new AdminUserService(adminUserRepository);
        ReflectionTestUtils.setField(adminUserService, "maxFailedAttempts", 5);
        ReflectionTestUtils.setField(adminUserService, "lockDurationMinutes", 15L);
    }

    @Test
    void failedAttemptsAccumulateThenLockOnFifth() {
        AdminUser admin = TestData.admin().build();
        when(adminUserRepository.findByEmailIgnoreCase(TestData.EMAIL))
                .thenReturn(Optional.of(admin));
        stubSave();

        for (int attempt = 1; attempt <= 4; attempt++) {
            adminUserService.recordFailedLogin(TestData.EMAIL);

            assertThat(admin.getFailedLoginAttempts()).isEqualTo(attempt);
            assertThat(admin.getLockedUntil()).isNull();
        }

        Instant before = Instant.now();
        adminUserService.recordFailedLogin(TestData.EMAIL);

        assertThat(admin.getFailedLoginAttempts()).isZero();
        assertThat(admin.getLockedUntil()).isAfter(before);
        assertThat(admin.getLockedUntil()).isBefore(before.plusSeconds(16 * 60));
    }

    @Test
    void failedLoginForUnknownEmailIsIgnored() {
        when(adminUserRepository.findByEmailIgnoreCase("missing@offerdesk.local"))
                .thenReturn(Optional.empty());

        adminUserService.recordFailedLogin("missing@offerdesk.local");

        verify(adminUserRepository, never()).save(any(AdminUser.class));
    }

    @Test
    void successfulLoginResetsState() {
        AdminUser admin = TestData.admin().build();
        admin.setFailedLoginAttempts(4);
        admin.setLockedUntil(Instant.now().plusSeconds(600));
        when(adminUserRepository.findById(99L)).thenReturn(Optional.of(admin));
        stubSave();

        Instant before = Instant.now();
        AdminUser returned = adminUserService.recordSuccessfulLogin(99L);

        assertThat(returned.getFailedLoginAttempts()).isZero();
        assertThat(returned.getLockedUntil()).isNull();
        assertThat(returned.getLastLoginAt()).isNotNull().isAfter(before.minusSeconds(1));
        verify(adminUserRepository).save(admin);
    }

    @Test
    void successfulLoginForMissingAdminThrows() {
        when(adminUserRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminUserService.recordSuccessfulLogin(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("no longer exists");
    }

    @Test
    void configuredThresholdIsHonored() {
        ReflectionTestUtils.setField(adminUserService, "maxFailedAttempts", 3);
        AdminUser admin = TestData.admin().build();
        when(adminUserRepository.findByEmailIgnoreCase(TestData.EMAIL))
                .thenReturn(Optional.of(admin));
        stubSave();

        adminUserService.recordFailedLogin(TestData.EMAIL);
        adminUserService.recordFailedLogin(TestData.EMAIL);
        assertThat(admin.getLockedUntil()).isNull();

        adminUserService.recordFailedLogin(TestData.EMAIL);

        assertThat(admin.getFailedLoginAttempts()).isZero();
        assertThat(admin.getLockedUntil()).isAfter(Instant.now());
    }

    private void stubSave() {
        when(adminUserRepository.save(any(AdminUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }
}
