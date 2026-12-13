package com.offerdesk.offer_desk.admin.service;

import com.offerdesk.offer_desk.applications.domain.DriveApplication;
import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.applications.service.ApplicationMapper;
import com.offerdesk.offer_desk.common.ConflictException;
import com.offerdesk.offer_desk.common.Department;
import com.offerdesk.offer_desk.common.NotFoundException;
import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveRequest;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveResponse;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import com.offerdesk.offer_desk.drives.service.CompanyDriveMapper;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDriveService {

    private final CompanyDriveRepository companyDriveRepository;
    private final DriveApplicationRepository driveApplicationRepository;
    private final CompanyDriveMapper driveMapper;
    private final ApplicationMapper applicationMapper;

    @Transactional(readOnly = true)
    public List<CompanyDriveResponse> listDrives() {
        return companyDriveRepository.findAll().stream().map(driveMapper::toResponse).toList();
    }

    @Transactional
    public CompanyDriveResponse createDrive(CompanyDriveRequest request) {
        CompanyDrive drive = new CompanyDrive();
        applyRequest(drive, request);
        return driveMapper.toResponse(companyDriveRepository.save(drive));
    }

    @Transactional
    public CompanyDriveResponse updateDrive(Long companyId, CompanyDriveRequest request) {
        CompanyDrive drive =
                companyDriveRepository
                        .findByIdForUpdate(companyId)
                        .orElseThrow(() -> new NotFoundException("Company drive not found"));
        if (drive.isFinalized()) {
            throw new ConflictException("Finalized drives cannot be edited");
        }
        applyRequest(drive, request);
        return driveMapper.toResponse(companyDriveRepository.save(drive));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> applicants(Long companyId) {
        findDrive(companyId);
        return driveApplicationRepository.findAllByCompanyDriveIdOrderByAppliedAtAsc(companyId)
                .stream().map(applicationMapper::toResponse).toList();
    }

    @Transactional
    public void removeApplicant(Long companyId, Long applicationId) {
        CompanyDrive drive = companyDriveRepository.findByIdForUpdate(companyId)
                .orElseThrow(() -> new NotFoundException("Company drive not found"));
        if (drive.isFinalized()) {
            throw new ConflictException("Applicants cannot be removed after the list is finalized");
        }
        DriveApplication application = driveApplicationRepository.findById(applicationId)
                .filter(item -> item.getCompanyDrive().getId().equals(companyId))
                .orElseThrow(() -> new NotFoundException("Application not found"));
        driveApplicationRepository.delete(application);
    }

    @Transactional
    public CompanyDriveResponse finalizeApplicants(Long companyId) {
        CompanyDrive drive = companyDriveRepository.findByIdForUpdate(companyId)
                .orElseThrow(() -> new NotFoundException("Company drive not found"));
        if (drive.isFinalized()) {
            throw new ConflictException("This company drive has already been finalized");
        }
        if (driveApplicationRepository.countByCompanyDriveId(companyId) == 0) {
            throw new ConflictException("There are no applicants to finalize");
        }
        drive.setFinalized(true);
        drive.setFinalizedAt(Instant.now());
        return driveMapper.toResponse(drive);
    }

    private CompanyDrive findDrive(Long id) {
        return companyDriveRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Company drive not found"));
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
                request.eligibleDepartments().stream()
                        .map(Department::canonical)
                        .distinct()
                        .toList());
        drive.setEligibilityCriteria(request.eligibilityCriteria().stream().map(String::trim).distinct().toList());
    }
}