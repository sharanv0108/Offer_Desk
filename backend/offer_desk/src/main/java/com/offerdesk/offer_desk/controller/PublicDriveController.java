package com.offerdesk.offer_desk.controller;

import com.offerdesk.offer_desk.dto.response.ApplicationResponse;
import com.offerdesk.offer_desk.dto.response.CompanyDriveResponse;
import com.offerdesk.offer_desk.dto.response.FinalizedStudentResponse;
import com.offerdesk.offer_desk.dto.request.StudentApplicationRequest;
import com.offerdesk.offer_desk.service.DriveService;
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

    private final DriveService driveService;

    @GetMapping
    public List<CompanyDriveResponse> listDrives() {
        return driveService.publicDrives();
    }

    @GetMapping("/{companyId}")
    public CompanyDriveResponse getDrive(@PathVariable Long companyId) {
        return driveService.publicDrive(companyId);
    }

    @PostMapping("/{companyId}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(
            @PathVariable Long companyId,
            @Valid @RequestBody StudentApplicationRequest request) {
        return driveService.apply(companyId, request);
    }

    @GetMapping("/{companyId}/finalized-applicants")
    public List<FinalizedStudentResponse> finalizedApplicants(@PathVariable Long companyId) {
        return driveService.finalizedStudents(companyId);
    }
}
