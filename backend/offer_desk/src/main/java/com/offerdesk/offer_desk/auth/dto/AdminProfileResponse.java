package com.offerdesk.offer_desk.auth.dto;

import com.offerdesk.offer_desk.admin.AdminRole;
import com.offerdesk.offer_desk.admin.AdminUser;
import java.time.Instant;

public record AdminProfileResponse(
        Long id, String email, String fullName, AdminRole role, Instant lastLoginAt) {

    public static AdminProfileResponse from(AdminUser admin) {
        return new AdminProfileResponse(
                admin.getId(),
                admin.getEmail(),
                admin.getFullName(),
                admin.getRole(),
                admin.getLastLoginAt());
    }
}
