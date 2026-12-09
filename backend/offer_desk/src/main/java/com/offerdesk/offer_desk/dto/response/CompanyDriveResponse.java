package com.offerdesk.offer_desk.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CompanyDriveResponse(
        Long id,
        String companyName,
        String role,
        String description,
        String location,
        String salaryPackage,
        LocalDate applicationDeadline,
        BigDecimal minimumCgpa,
        List<String> eligibleDepartments,
        List<String> eligibilityCriteria,
        boolean finalized,
        Instant finalizedAt,
        long applicantCount) {}
