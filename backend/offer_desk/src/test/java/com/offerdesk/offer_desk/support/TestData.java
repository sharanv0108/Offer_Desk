package com.offerdesk.offer_desk.support;

import com.offerdesk.offer_desk.admin.domain.AdminRole;
import com.offerdesk.offer_desk.admin.domain.AdminUser;

public final class TestData {

    public static final String USERNAME = "placement.admin";
    public static final String PASSWORD = "Admin@12345";

    private TestData() {}

    public static AdminUser.AdminUserBuilder admin() {
        return AdminUser.builder()
                .username(USERNAME)
                .password("not-used")
                .role(AdminRole.ADMIN);
    }

    public static String loginBody(String username, String password) {
        return "{\"username\":\"" + escape(username) + "\",\"password\":\"" + escape(password) + "\"}";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
