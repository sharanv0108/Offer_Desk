package com.offerdesk.offer_desk.applications.service;

import com.offerdesk.offer_desk.applications.domain.DriveApplication;
import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.applications.dto.StudentApplicationRequest;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.common.ConflictException;
import com.offerdesk.offer_desk.common.IneligibleException;
import com.offerdesk.offer_desk.common.NotFoundException;
import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import java.time.LocalDate;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentApplicationService {

    private final CompanyDriveRepository companyDriveRepository;
    private final DriveApplicationRepository driveApplicationRepository;
    private final ApplicationMapper applicationMapper;

    @Transactional
    public ApplicationResponse apply(Long companyId, StudentApplicationRequest request) {
        CompanyDrive drive = companyDriveRepository.findByIdForUpdate(companyId)
                .orElseThrow(() -> new NotFoundException("Company drive not found"));

        if (drive.isFinalized()) {
            throw new ConflictException("Applications are closed for this company drive");
        }
        if (LocalDate.now().isAfter(drive.getApplicationDeadline())) {
            throw new ConflictException("The application deadline has passed");
        }
        boolean eligibleDepartment = drive.getEligibleDepartments().stream()
                .anyMatch(department -> department.equalsIgnoreCase(request.department().trim()));
        if (!eligibleDepartment) {
            throw new IneligibleException(
                    "Your department does not meet this drive's eligibility requirements");
        }
        if (request.cgpa().compareTo(drive.getMinimumCgpa()) < 0) {
            throw new IneligibleException(
                    "Your CGPA does not meet this drive's minimum eligibility requirement");
        }
        String email = request.studentEmail().trim().toLowerCase(Locale.ROOT);
        String studentId = request.studentId().trim().toLowerCase(Locale.ROOT);
        if (driveApplicationRepository.existsDuplicate(companyId, email, studentId)) {
            throw new ConflictException("An application already exists for this student");
        }

        DriveApplication application = new DriveApplication();
        application.setCompanyDrive(drive);
        application.setStudentName(request.studentName().trim());
        application.setStudentEmail(email);
        application.setStudentId(request.studentId().trim());
        application.setDepartment(request.department().trim());
        application.setCgpa(request.cgpa());
        application.setPhone(request.phone().trim());
        application.setResumeUrl(request.resumeUrl().trim());
        DriveApplication saved = driveApplicationRepository.save(application);
        return applicationMapper.toResponse(saved);
    }
}
