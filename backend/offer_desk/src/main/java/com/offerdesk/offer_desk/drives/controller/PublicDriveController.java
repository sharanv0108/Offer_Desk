package com.offerdesk.offer_desk.drives.controller;

import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveResponse;
import com.offerdesk.offer_desk.applications.dto.FinalizedStudentResponse;
import com.offerdesk.offer_desk.applications.dto.StudentApplicationRequest;
import com.offerdesk.offer_desk.applications.service.StudentApplicationService;
import com.offerdesk.offer_desk.drives.service.PublicDriveService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class PublicDriveController {

    private final PublicDriveService publicDriveService;
    private final StudentApplicationService studentApplicationService;

    @GetMapping
    public List<CompanyDriveResponse> listDrives() {
        return publicDriveService.listDrives();
    }

    @GetMapping("/{companyId}")
    public CompanyDriveResponse getDrive(@PathVariable Long companyId) {
        return publicDriveService.getDrive(companyId);
    }

    @PostMapping("/{companyId}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(
            @PathVariable Long companyId,
            @Valid @RequestBody StudentApplicationRequest request) {
        return studentApplicationService.apply(companyId, request);
    }

    @GetMapping("/{companyId}/finalized-applicants")
    public List<FinalizedStudentResponse> finalizedApplicants(@PathVariable Long companyId) {
        return publicDriveService.finalizedStudents(companyId);
    }
}
