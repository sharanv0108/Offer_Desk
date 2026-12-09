package com.offerdesk.offer_desk.support;

import com.offerdesk.offer_desk.admin.AdminRole;
import com.offerdesk.offer_desk.admin.AdminUser;

/** Shared fixtures for authentication tests. */
public final class TestData {

    public static final String EMAIL = "admin@offerdesk.local";
    public static final String PASSWORD = "Admin@12345";
    public static final String FULL_NAME = "Offer Desk Admin";

    private TestData() {}

    public static AdminUser.AdminUserBuilder admin() {
        return AdminUser.builder()
                .email(EMAIL)
                .passwordHash("not-used")
                .fullName(FULL_NAME)
                .role(AdminRole.ADMIN)
                .enabled(true);
    }

    public static String loginBody(String email, String password) {
        return "{\"email\":\"" + escape(email) + "\",\"password\":\"" + escape(password) + "\"}";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
