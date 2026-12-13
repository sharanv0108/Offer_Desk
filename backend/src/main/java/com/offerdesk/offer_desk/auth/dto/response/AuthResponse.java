package com.offerdesk.offer_desk.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.offerdesk.offer_desk.students.dto.StudentAccountResponse;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        AdminProfileResponse admin,
        StudentAccountResponse student) {

    public static AuthResponse bearer(
            String accessToken,
            String refreshToken,
            long expiresIn,
            AdminProfileResponse admin) {
        return new AuthResponse(accessToken, refreshToken, "Bearer", expiresIn, admin, null);
    }

    public static AuthResponse bearerForStudent(
            String accessToken,
            String refreshToken,
            long expiresIn,
            StudentAccountResponse student) {
        return new AuthResponse(accessToken, refreshToken, "Bearer", expiresIn, null, student);
    }
}
