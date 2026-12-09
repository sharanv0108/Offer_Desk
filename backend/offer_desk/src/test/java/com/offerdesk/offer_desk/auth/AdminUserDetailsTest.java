package com.offerdesk.offer_desk.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.auth.security.AdminUserDetails;
import com.offerdesk.offer_desk.support.TestData;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

class AdminUserDetailsTest {

    @Test
    void exposesAdminAuthorityAndCredentials() {
        AdminUser admin = TestData.admin().passwordHash("hashed").build();

        AdminUserDetails details = new AdminUserDetails(admin);

        assertThat(details.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
        assertThat(details.getUsername()).isEqualTo(TestData.EMAIL);
        assertThat(details.getPassword()).isEqualTo("hashed");
        assertThat(details.isAccountNonExpired()).isTrue();
        assertThat(details.isCredentialsNonExpired()).isTrue();
    }

    @Test
    void accountWithoutLockIsUnlocked() {
        AdminUserDetails details = new AdminUserDetails(TestData.admin().build());

        assertThat(details.isAccountNonLocked()).isTrue();
    }

    @Test
    void expiredLockIsUnlocked() {
        AdminUser admin = TestData.admin().lockedUntil(Instant.now().minusSeconds(1)).build();

        assertThat(new AdminUserDetails(admin).isAccountNonLocked()).isTrue();
    }

    @Test
    void futureLockIsLocked() {
        AdminUser admin = TestData.admin().lockedUntil(Instant.now().plusSeconds(60)).build();

        assertThat(new AdminUserDetails(admin).isAccountNonLocked()).isFalse();
    }

    @Test
    void enabledFlagMirrorsEntity() {
        assertThat(new AdminUserDetails(TestData.admin().enabled(false).build()).isEnabled())
                .isFalse();
        assertThat(new AdminUserDetails(TestData.admin().enabled(true).build()).isEnabled())
                .isTrue();
    }
}
