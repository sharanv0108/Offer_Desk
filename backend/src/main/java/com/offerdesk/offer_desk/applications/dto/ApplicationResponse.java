package com.offerdesk.offer_desk.applications.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ApplicationResponse(
        Long id,
        String studentName,
        String studentEmail,
        String studentId,
        String registerNumber,
        String department,
        BigDecimal cgpa,
        String phone,
        String resumeUrl,
        Instant appliedAt) {}
