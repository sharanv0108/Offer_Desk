package com.offerdesk.offer_desk.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CompanyDriveRequest(
        @NotBlank @Size(max = 150) String companyName,
        @NotBlank @Size(max = 120) String role,
        @NotBlank @Size(max = 3000) String description,
        @NotBlank @Size(max = 150) String location,
        @NotBlank @Size(max = 100) String salaryPackage,
        @NotNull @FutureOrPresent LocalDate applicationDeadline,
        @NotNull @DecimalMin("0.00") @DecimalMax("10.00") BigDecimal minimumCgpa,
        @NotEmpty @Size(max = 30) List<@NotBlank @Size(max = 100) String> eligibleDepartments,
        @NotEmpty @Size(max = 30) List<@NotBlank @Size(max = 300) String> eligibilityCriteria) {}
