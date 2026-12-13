package com.offerdesk.offer_desk.drives.service;

import com.offerdesk.offer_desk.applications.domain.DriveApplication;
import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.applications.mapper.ApplicationMapper;
import com.offerdesk.offer_desk.common.exception.ConflictException;
import com.offerdesk.offer_desk.common.Department;
import com.offerdesk.offer_desk.common.exception.NotFoundException;
import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveRequest;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveResponse;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import com.offerdesk.offer_desk.drives.mapper.CompanyDriveMapper;
import com.offerdesk.offer_desk.logging.AuditActorResolver;
import com.offerdesk.offer_desk.logging.AuditEvent;
import com.offerdesk.offer_desk.logging.AuditLogger;
import com.offerdesk.offer_desk.logging.AuditOutcome;
import com.offerdesk.offer_desk.logging.AuditReason;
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
    private final AuditLogger auditLogger;
    private final AuditActorResolver auditActorResolver;

    @Transactional(readOnly = true)
    public List<CompanyDriveResponse> listDrives() {
        return companyDriveRepository.findAll().stream().map(driveMapper::toResponse).toList();
    }

    @Transactional
    public CompanyDriveResponse createDrive(CompanyDriveRequest request) {
        CompanyDrive drive = new CompanyDrive();
        applyRequest(drive, request);
        CompanyDriveResponse response = driveMapper.toResponse(companyDriveRepository.save(drive));
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.successAfterCommit(
                AuditEvent.DRIVE_CREATED,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                null,
                response.id(),
                null,
                null);
        return response;
    }

    @Transactional
    public CompanyDriveResponse updateDrive(Long companyId, CompanyDriveRequest request) {
        CompanyDrive drive =
                companyDriveRepository
                        .findByIdForUpdate(companyId)
                        .orElseThrow(() -> new NotFoundException("Company drive not found"));
        if (drive.isFinalized()) {
            rejectUpdate(companyId, AuditReason.DRIVE_FINALIZED);
            throw new ConflictException("Finalized drives cannot be edited");
        }
        applyRequest(drive, request);
        CompanyDriveResponse response = driveMapper.toResponse(companyDriveRepository.save(drive));
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.successAfterCommit(
                AuditEvent.DRIVE_UPDATED,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                null,
                response.id(),
                null,
                null);
        return response;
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
            rejectRemoval(companyId, applicationId, AuditReason.DRIVE_FINALIZED);
            throw new ConflictException("Applicants cannot be removed after the list is finalized");
        }
        DriveApplication application = driveApplicationRepository.findById(applicationId)
                .filter(item -> item.getCompanyDrive().getId().equals(companyId))
                .orElseThrow(() -> new NotFoundException("Application not found"));
        driveApplicationRepository.delete(application);
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.successAfterCommit(
                AuditEvent.APPLICATION_REMOVED,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                null,
                companyId,
                applicationId,
                null);
    }

    @Transactional
    public CompanyDriveResponse finalizeApplicants(Long companyId) {
        CompanyDrive drive = companyDriveRepository.findByIdForUpdate(companyId)
                .orElseThrow(() -> new NotFoundException("Company drive not found"));
        if (drive.isFinalized()) {
            rejectFinalization(companyId, AuditReason.ALREADY_FINALIZED);
            throw new ConflictException("This company drive has already been finalized");
        }
        long applicantCount = driveApplicationRepository.countByCompanyDriveId(companyId);
        if (applicantCount == 0) {
            rejectFinalization(companyId, AuditReason.EMPTY_APPLICANT_LIST);
            throw new ConflictException("There are no applicants to finalize");
        }
        drive.setFinalized(true);
        drive.setFinalizedAt(Instant.now());
        CompanyDriveResponse response = driveMapper.toResponse(drive);
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.successAfterCommit(
                AuditEvent.DRIVE_FINALIZED,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                null,
                companyId,
                null,
                (int) applicantCount);
        return response;
    }

    private void rejectUpdate(Long driveId, AuditReason reason) {
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.record(
                AuditEvent.DRIVE_UPDATE_REJECTED,
                AuditOutcome.FAILURE,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                null,
                driveId,
                null,
                null,
                reason);
    }

    private void rejectRemoval(Long driveId, Long applicationId, AuditReason reason) {
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.record(
                AuditEvent.APPLICATION_REMOVAL_REJECTED,
                AuditOutcome.FAILURE,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                null,
                driveId,
                applicationId,
                null,
                reason);
    }

    private void rejectFinalization(Long driveId, AuditReason reason) {
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.record(
                AuditEvent.DRIVE_FINALIZATION_REJECTED,
                AuditOutcome.FAILURE,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                null,
                driveId,
                null,
                null,
                reason);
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
