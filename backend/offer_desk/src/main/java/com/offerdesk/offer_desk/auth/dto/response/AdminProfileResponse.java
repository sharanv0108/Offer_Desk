package com.offerdesk.offer_desk.auth.dto.response;

import com.offerdesk.offer_desk.admin.domain.AdminRole;
import com.offerdesk.offer_desk.admin.domain.AdminUser;

public record AdminProfileResponse(Long id, String username, AdminRole role) {

    public static AdminProfileResponse from(AdminUser admin) {
        return new AdminProfileResponse(admin.getId(), admin.getUsername(), admin.getRole());
    }
}
