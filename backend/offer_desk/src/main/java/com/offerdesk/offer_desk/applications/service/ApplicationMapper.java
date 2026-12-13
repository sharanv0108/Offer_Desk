package com.offerdesk.offer_desk.applications.service;

import com.offerdesk.offer_desk.applications.domain.DriveApplication;
import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.applications.dto.FinalizedStudentResponse;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public ApplicationResponse toResponse(DriveApplication application) {
        return new ApplicationResponse(
                application.getId(),
                application.getStudentName(),
                application.getStudentEmail(),
                application.getStudentId(),
                application.getRegisterNumber(),
                application.getDepartment(),
                application.getCgpa(),
                application.getPhone(),
                application.getResumeUrl(),
                application.getAppliedAt());
    }

    public FinalizedStudentResponse toFinalized(DriveApplication application) {
        return new FinalizedStudentResponse(
                application.getStudentId(),
                application.getRegisterNumber(),
                application.getStudentName(),
                application.getDepartment());
    }
}
