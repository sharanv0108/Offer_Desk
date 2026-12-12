package com.offerdesk.offer_desk.drives.service;

import com.offerdesk.offer_desk.applications.dto.FinalizedStudentResponse;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveResponse;
import com.offerdesk.offer_desk.drives.repository.CompanyDriveRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PublicDriveService {

    private final CompanyDriveRepository companyDriveRepository;
    private final DriveApplicationRepository driveApplicationRepository;
    private final CompanyDriveMapper driveMapper;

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
            throw conflict("The applicant list has not been finalized");
        }
        return driveApplicationRepository.findAllByCompanyDriveIdOrderByAppliedAtAsc(companyId)
                .stream()
                .map(application -> new FinalizedStudentResponse(
                        application.getStudentName(), application.getDepartment()))
                .toList();
    }

    private CompanyDrive findDrive(Long id) {
        return companyDriveRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Company drive not found"));
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
