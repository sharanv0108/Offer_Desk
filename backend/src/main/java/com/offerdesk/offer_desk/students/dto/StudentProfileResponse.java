package com.offerdesk.offer_desk.students.dto;

import java.math.BigDecimal;

public record StudentProfileResponse(
        String studentName,
        String studentEmail,
        String studentId,
        String registerNumber,
        String department,
        BigDecimal cgpa,
        String phone,
        String resumeUrl) {}
