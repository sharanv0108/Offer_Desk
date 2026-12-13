package com.offerdesk.offer_desk.drives.service;

import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompanyDriveMapper {

    private final DriveApplicationRepository driveApplicationRepository;

    public CompanyDriveResponse toResponse(CompanyDrive drive) {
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
}
