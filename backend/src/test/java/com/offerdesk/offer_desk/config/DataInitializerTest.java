package com.offerdesk.offer_desk.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.offerdesk.offer_desk.admin.domain.AdminRole;
import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.students.repository.StudentProfileRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock private AdminUserRepository adminUserRepository;
    @Mock private StudentUserRepository studentUserRepository;
    @Mock private StudentProfileRepository studentProfileRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private final ApplicationArguments arguments = mock(ApplicationArguments.class);

    private DataInitializer dataInitializer;

    @BeforeEach
    void setUp() {
        dataInitializer =
                new DataInitializer(
                        adminUserRepository,
                        studentUserRepository,
                        studentProfileRepository,
                        passwordEncoder);
        ReflectionTestUtils.setField(dataInitializer, "seedEnabled", true);
        ReflectionTestUtils.setField(dataInitializer, "defaultUsername", "Admin.Officer");
        ReflectionTestUtils.setField(dataInitializer, "defaultPassword", "Admin@12345");
        ReflectionTestUtils.setField(dataInitializer, "studentSeedEnabled", false);
    }

    @Test
    void seedsAdminWhenTableIsEmpty() {
        when(adminUserRepository.count()).thenReturn(0L);
        when(adminUserRepository.save(any(AdminUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        dataInitializer.run(arguments);

        ArgumentCaptor<AdminUser> captor = ArgumentCaptor.forClass(AdminUser.class);
        verify(adminUserRepository).save(captor.capture());
        AdminUser saved = captor.getValue();

        assertThat(saved.getUsername()).isEqualTo("admin.officer");
        assertThat(saved.getRole()).isEqualTo(AdminRole.ADMIN);
        assertThat(saved.getPassword()).isNotEqualTo("Admin@12345");
        assertThat(passwordEncoder.matches("Admin@12345", saved.getPassword())).isTrue();
    }

    @Test
    void skipsWhenAdminAlreadyExists() {
        when(adminUserRepository.count()).thenReturn(1L);

        dataInitializer.run(arguments);

        verify(adminUserRepository, never()).save(any(AdminUser.class));
    }

    @Test
    void skipsWhenSeedingDisabled() {
        ReflectionTestUtils.setField(dataInitializer, "seedEnabled", false);

        dataInitializer.run(arguments);

        verifyNoInteractions(adminUserRepository);
    }

    @Test
    void skipsWhenDefaultPasswordIsTooShort() {
        ReflectionTestUtils.setField(dataInitializer, "defaultPassword", "short");
        when(adminUserRepository.count()).thenReturn(0L);

        dataInitializer.run(arguments);

        verify(adminUserRepository, never()).save(any(AdminUser.class));
    }
}
