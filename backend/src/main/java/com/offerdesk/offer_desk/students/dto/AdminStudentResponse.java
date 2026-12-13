package com.offerdesk.offer_desk.students.dto;

import java.math.BigDecimal;

public record AdminStudentResponse(
        Long id,
        String studentId,
        String registerNumber,
        String studentName,
        String studentEmail,
        String department,
        BigDecimal cgpa,
        String phone,
        String resumeUrl) {}
