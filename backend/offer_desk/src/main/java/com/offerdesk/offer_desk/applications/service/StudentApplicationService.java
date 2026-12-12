package com.offerdesk.offer_desk.applications.service;

import com.offerdesk.offer_desk.applications.domain.DriveApplication;
import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.applications.dto.StudentApplicationRequest;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import java.time.LocalDate;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StudentApplicationService {

    private final CompanyDriveRepository companyDriveRepository;
    private final DriveApplicationRepository driveApplicationRepository;

    @Transactional
    public ApplicationResponse apply(Long companyId, StudentApplicationRequest request) {
        CompanyDrive drive = companyDriveRepository.findByIdForUpdate(companyId)
                .orElseThrow(() -> notFound("Company drive not found"));

        if (drive.isFinalized()) {
            throw conflict("Applications are closed for this company drive");
        }
        if (LocalDate.now().isAfter(drive.getApplicationDeadline())) {
            throw conflict("The application deadline has passed");
        }
        boolean eligibleDepartment = drive.getEligibleDepartments().stream()
                .anyMatch(department -> department.equalsIgnoreCase(request.department().trim()));
        if (!eligibleDepartment) {
            throw ineligible("Your department does not meet this drive's eligibility requirements");
        }
        if (request.cgpa().compareTo(drive.getMinimumCgpa()) < 0) {
            throw ineligible("Your CGPA does not meet this drive's minimum eligibility requirement");
        }
        String email = request.studentEmail().trim().toLowerCase(Locale.ROOT);
        String studentId = request.studentId().trim().toLowerCase(Locale.ROOT);
        if (driveApplicationRepository.existsDuplicate(companyId, email, studentId)) {
            throw conflict("An application already exists for this student");
        }

        DriveApplication application = new DriveApplication();
        application.setCompanyDrive(drive);
        application.setStudentName(request.studentName().trim());
        application.setStudentEmail(email);
        application.setStudentId(request.studentId().trim());
        application.setDepartment(request.department().trim());
        application.setCgpa(request.cgpa());
        DriveApplication saved = driveApplicationRepository.save(application);
        return new ApplicationResponse(saved.getId(), saved.getStudentName(),
                saved.getStudentEmail(), saved.getStudentId(), saved.getDepartment(),
                saved.getCgpa(), saved.getAppliedAt());
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private ResponseStatusException ineligible(String message) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
