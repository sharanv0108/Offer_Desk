package com.offerdesk.offer_desk.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.auth.security.AdminUserDetails;
import com.offerdesk.offer_desk.support.TestData;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

class AdminUserDetailsTest {

    @Test
    void exposesAdminAuthorityAndCredentials() {
        AdminUser admin = TestData.admin().password("hashed").build();

        AdminUserDetails details = new AdminUserDetails(admin);

        assertThat(details.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
        assertThat(details.getUsername()).isEqualTo(TestData.USERNAME);
        assertThat(details.getPassword()).isEqualTo("hashed");
        assertThat(details.isAccountNonExpired()).isTrue();
        assertThat(details.isCredentialsNonExpired()).isTrue();
    }

    @Test
    void accountIsEnabledAndNeverLocked() {
        AdminUserDetails details = new AdminUserDetails(TestData.admin().build());
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.isAccountNonLocked()).isTrue();
    }
}
