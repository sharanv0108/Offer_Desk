package com.offerdesk.offer_desk.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record ApplicationResponse(
        Long id,
        String studentName,
        String studentEmail,
        String studentId,
        String department,
        BigDecimal cgpa,
        Instant appliedAt) {}
