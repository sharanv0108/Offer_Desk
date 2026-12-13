package com.offerdesk.offer_desk.students.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminStudentCreateRequest(
        @NotBlank @Size(max = 50) String studentId,
        @NotBlank @Size(max = 50) String registerNumber) {}
