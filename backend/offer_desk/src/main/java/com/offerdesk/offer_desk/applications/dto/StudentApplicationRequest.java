package com.offerdesk.offer_desk.applications.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record StudentApplicationRequest(
        @NotBlank @Size(max = 150) String studentName,
        @NotBlank @Email @Size(max = 254) String studentEmail,
        @NotBlank @Size(max = 50) String studentId,
        @NotBlank @Size(max = 50) String registerNumber,
        @NotBlank @Size(max = 100) String department,
        @NotNull @DecimalMin("0.00") @DecimalMax("10.00") BigDecimal cgpa,
        @NotBlank @Size(max = 20) String phone,
        @NotBlank @Size(max = 500) String resumeUrl) {}
