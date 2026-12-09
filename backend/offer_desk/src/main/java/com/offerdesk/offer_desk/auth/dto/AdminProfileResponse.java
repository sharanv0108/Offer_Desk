package com.offerdesk.offer_desk.auth.dto;

import com.offerdesk.offer_desk.admin.AdminRole;
import com.offerdesk.offer_desk.admin.AdminUser;

public record AdminProfileResponse(Long id, String username, AdminRole role) {

    public static AdminProfileResponse from(AdminUser admin) {
        return new AdminProfileResponse(admin.getId(), admin.getUsername(), admin.getRole());
    }
}
