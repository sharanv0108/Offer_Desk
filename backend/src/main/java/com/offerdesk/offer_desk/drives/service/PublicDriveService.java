package com.offerdesk.offer_desk.drives.service;

import com.offerdesk.offer_desk.applications.dto.FinalizedStudentResponse;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.applications.mapper.ApplicationMapper;
import com.offerdesk.offer_desk.common.exception.ConflictException;
import com.offerdesk.offer_desk.common.exception.NotFoundException;
import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveResponse;
import com.offerdesk.offer_desk.drives.mapper.CompanyDriveMapper;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PublicDriveService {

    private final CompanyDriveRepository companyDriveRepository;
    private final DriveApplicationRepository driveApplicationRepository;
    private final CompanyDriveMapper driveMapper;
    private final ApplicationMapper applicationMapper;

    @Transactional(readOnly = true)
    public List<CompanyDriveResponse> listDrives() {
        return companyDriveRepository.findAll().stream().map(driveMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CompanyDriveResponse getDrive(Long id) {
        return driveMapper.toResponse(findDrive(id));
    }

    @Transactional(readOnly = true)
    public List<FinalizedStudentResponse> finalizedStudents(Long companyId) {
        CompanyDrive drive = findDrive(companyId);
        if (!drive.isFinalized()) {
            throw new ConflictException("The applicant list has not been finalized");
        }
        return driveApplicationRepository.findAllByCompanyDriveIdOrderByAppliedAtAsc(companyId)
                .stream()
                .map(applicationMapper::toFinalized)
                .toList();
    }

    private CompanyDrive findDrive(Long id) {
        return companyDriveRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundException("Company drive not found"));
    }
}
