package com.offerdesk.offer_desk.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.offerdesk.offer_desk.admin.AdminRole;
import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.admin.AdminUserRepository;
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

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private final ApplicationArguments arguments = mock(ApplicationArguments.class);

    private DataInitializer dataInitializer;

    @BeforeEach
    void setUp() {
        dataInitializer = new DataInitializer(adminUserRepository, passwordEncoder);
        ReflectionTestUtils.setField(dataInitializer, "seedEnabled", true);
        ReflectionTestUtils.setField(dataInitializer, "defaultEmail", "Admin@OfferDesk.Local");
        ReflectionTestUtils.setField(dataInitializer, "defaultPassword", "Admin@12345");
        ReflectionTestUtils.setField(dataInitializer, "defaultFullName", "Offer Desk Admin");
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

        assertThat(saved.getEmail()).isEqualTo("admin@offerdesk.local");
        assertThat(saved.getFullName()).isEqualTo("Offer Desk Admin");
        assertThat(saved.getRole()).isEqualTo(AdminRole.ADMIN);
        assertThat(saved.isEnabled()).isTrue();
        assertThat(saved.getPasswordHash()).isNotEqualTo("Admin@12345");
        assertThat(passwordEncoder.matches("Admin@12345", saved.getPasswordHash())).isTrue();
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
