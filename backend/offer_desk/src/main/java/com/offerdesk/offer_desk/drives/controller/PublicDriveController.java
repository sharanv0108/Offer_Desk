package com.offerdesk.offer_desk.drives.controller;

import com.offerdesk.offer_desk.drives.dto.CompanyDriveResponse;
import com.offerdesk.offer_desk.applications.dto.FinalizedStudentResponse;
import com.offerdesk.offer_desk.drives.service.PublicDriveService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class PublicDriveController {

    private final PublicDriveService publicDriveService;

    @GetMapping
    public List<CompanyDriveResponse> listDrives() {
        return publicDriveService.listDrives();
    }

    @GetMapping("/{companyId}")
    public CompanyDriveResponse getDrive(@PathVariable Long companyId) {
        return publicDriveService.getDrive(companyId);
    }

    @GetMapping("/{companyId}/finalized-applicants")
    public List<FinalizedStudentResponse> finalizedApplicants(@PathVariable Long companyId) {
        return publicDriveService.finalizedStudents(companyId);
    }
}
