package com.offerdesk.offer_desk.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenRequest(
        @NotBlank(message = "Refresh token is required")
                @Size(max = 200, message = "Refresh token is invalid")
                String refreshToken) {}
