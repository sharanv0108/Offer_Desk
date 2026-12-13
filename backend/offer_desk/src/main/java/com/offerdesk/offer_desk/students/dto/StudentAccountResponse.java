package com.offerdesk.offer_desk.students.dto;

public record StudentAccountResponse(
        Long id, String username, String role, boolean profileCreated) {}
