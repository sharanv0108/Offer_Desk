package com.offerdesk.offer_desk.service;

import com.offerdesk.offer_desk.dto.response.ApplicationResponse;
import com.offerdesk.offer_desk.dto.request.CompanyDriveRequest;
import com.offerdesk.offer_desk.dto.response.CompanyDriveResponse;
import com.offerdesk.offer_desk.dto.response.FinalizedStudentResponse;
import com.offerdesk.offer_desk.dto.request.StudentApplicationRequest;
import com.offerdesk.offer_desk.entity.CompanyDrive;
import com.offerdesk.offer_desk.entity.DriveApplication;
import com.offerdesk.offer_desk.repository.CompanyDriveRepository;
import com.offerdesk.offer_desk.repository.DriveApplicationRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class DriveService {

    private final CompanyDriveRepository companyDriveRepository;
    private final DriveApplicationRepository driveApplicationRepository;

    @Transactional(readOnly = true)
    public List<CompanyDriveResponse> publicDrives() {
        return companyDriveRepository.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public CompanyDriveResponse publicDrive(Long id) {
        return response(findDrive(id));
    }

    @Transactional
    public CompanyDriveResponse createDrive(CompanyDriveRequest request) {
        CompanyDrive drive = new CompanyDrive();
        applyRequest(drive, request);
        return response(companyDriveRepository.save(drive));
    }

    @Transactional(readOnly = true)
    public List<CompanyDriveResponse> adminDrives() {
        return companyDriveRepository.findAll().stream().map(this::response).toList();
    }

    @Transactional
    public ApplicationResponse apply(Long companyId, StudentApplicationRequest request) {
        CompanyDrive drive =
                companyDriveRepository
                        .findByIdForUpdate(companyId)
                        .orElseThrow(() -> notFound("Company drive not found"));

        if (drive.isFinalized()) {
            throw conflict("Applications are closed for this company drive");
        }
        if (LocalDate.now().isAfter(drive.getApplicationDeadline())) {
            throw conflict("The application deadline has passed");
        }
        boolean eligibleDepartment =
                drive.getEligibleDepartments().stream()
                        .anyMatch(
                                department ->
                                        department.equalsIgnoreCase(request.department().trim()));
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
        application.setPhone(request.phone().trim());
        application.setResumeUrl(request.resumeUrl().trim());
        return applicationResponse(driveApplicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> applicants(Long companyId) {
        findDrive(companyId);
        return driveApplicationRepository.findAllByCompanyDriveIdOrderByAppliedAtAsc(companyId)
                .stream()
                .map(this::applicationResponse)
                .toList();
    }

    @Transactional
    public void removeApplicant(Long companyId, Long applicationId) {
        CompanyDrive drive =
                companyDriveRepository
                        .findByIdForUpdate(companyId)
                        .orElseThrow(() -> notFound("Company drive not found"));
        if (drive.isFinalized()) {
            throw conflict("Applicants cannot be removed after the list is finalized");
        }
        DriveApplication application =
                driveApplicationRepository
                        .findById(applicationId)
                        .filter(item -> item.getCompanyDrive().getId().equals(companyId))
                        .orElseThrow(
                                () -> notFound("Application not found"));
        driveApplicationRepository.delete(application);
    }

    @Transactional
    public CompanyDriveResponse finalizeApplicants(Long companyId) {
        CompanyDrive drive =
                companyDriveRepository
                        .findByIdForUpdate(companyId)
                        .orElseThrow(() -> notFound("Company drive not found"));
        if (drive.isFinalized()) {
            throw conflict("This company drive has already been finalized");
        }
        if (driveApplicationRepository.countByCompanyDriveId(companyId) == 0) {
            throw conflict("There are no applicants to finalize");
        }
        drive.setFinalized(true);
        drive.setFinalizedAt(Instant.now());
        return response(drive);
    }

    @Transactional(readOnly = true)
    public List<FinalizedStudentResponse> finalizedStudents(Long companyId) {
        CompanyDrive drive = findDrive(companyId);
        if (!drive.isFinalized()) {
            throw conflict("The applicant list has not been finalized");
        }
        return driveApplicationRepository.findAllByCompanyDriveIdOrderByAppliedAtAsc(companyId)
                .stream()
                .map(
                        application ->
                                new FinalizedStudentResponse(
                                        application.getStudentId(),
                                        application.getStudentName(),
                                        application.getDepartment()))
                .toList();
    }

    private CompanyDrive findDrive(Long id) {
        return companyDriveRepository
                .findById(id)
                .orElseThrow(() -> notFound("Company drive not found"));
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

    private void applyRequest(CompanyDrive drive, CompanyDriveRequest request) {
        drive.setCompanyName(request.companyName().trim());
        drive.setRole(request.role().trim());
        drive.setDescription(request.description().trim());
        drive.setLocation(request.location().trim());
        drive.setSalaryPackage(request.salaryPackage().trim());
        drive.setApplicationDeadline(request.applicationDeadline());
        drive.setMinimumCgpa(request.minimumCgpa());
        drive.setEligibleDepartments(
                request.eligibleDepartments().stream().map(String::trim).distinct().toList());
        drive.setEligibilityCriteria(
                request.eligibilityCriteria().stream().map(String::trim).distinct().toList());
    }

    private CompanyDriveResponse response(CompanyDrive drive) {
        return new CompanyDriveResponse(
                drive.getId(),
                drive.getCompanyName(),
                drive.getRole(),
                drive.getDescription(),
                drive.getLocation(),
                drive.getSalaryPackage(),
                drive.getApplicationDeadline(),
                drive.getMinimumCgpa(),
                List.copyOf(drive.getEligibleDepartments()),
                List.copyOf(drive.getEligibilityCriteria()),
                drive.isFinalized(),
                drive.getFinalizedAt(),
                driveApplicationRepository.countByCompanyDriveId(drive.getId()));
    }

    private ApplicationResponse applicationResponse(DriveApplication application) {
        return new ApplicationResponse(
                application.getId(),
                application.getStudentName(),
                application.getStudentEmail(),
                application.getStudentId(),
                application.getDepartment(),
                application.getCgpa(),
                application.getPhone(),
                application.getResumeUrl(),
                application.getAppliedAt());
    }
}
