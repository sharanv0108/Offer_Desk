package com.offerdesk.offer_desk.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Username is required")
                @Size(max = 150, message = "Username must be at most 150 characters")
                String username,
        @NotBlank(message = "Password is required")
                @Size(max = 72, message = "Password must be at most 72 characters")
                String password) {}
