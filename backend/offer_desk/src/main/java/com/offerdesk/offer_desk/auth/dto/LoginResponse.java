package com.offerdesk.offer_desk.auth.dto;

public record LoginResponse(
        String accessToken, String tokenType, long expiresIn, AdminProfileResponse admin) {

    public static LoginResponse bearer(
            String accessToken, long expiresIn, AdminProfileResponse admin) {
        return new LoginResponse(accessToken, "Bearer", expiresIn, admin);
    }
}
