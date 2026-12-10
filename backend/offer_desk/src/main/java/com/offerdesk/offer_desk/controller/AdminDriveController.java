package com.offerdesk.offer_desk.controller;

import com.offerdesk.offer_desk.dto.response.ApplicationResponse;
import com.offerdesk.offer_desk.dto.request.CompanyDriveRequest;
import com.offerdesk.offer_desk.dto.response.CompanyDriveResponse;
import com.offerdesk.offer_desk.service.DriveService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/companies")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDriveController {

    private final DriveService driveService;

    @GetMapping
    public List<CompanyDriveResponse> listDrives() {
        return driveService.adminDrives();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyDriveResponse createDrive(@Valid @RequestBody CompanyDriveRequest request) {
        return driveService.createDrive(request);
    }

    @GetMapping("/{companyId}/applications")
    public List<ApplicationResponse> applicants(@PathVariable Long companyId) {
        return driveService.applicants(companyId);
    }

    @DeleteMapping("/{companyId}/applications/{applicationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeApplicant(
            @PathVariable Long companyId, @PathVariable Long applicationId) {
        driveService.removeApplicant(companyId, applicationId);
    }

    @PostMapping("/{companyId}/finalize")
    public CompanyDriveResponse finalizeApplicants(@PathVariable Long companyId) {
        return driveService.finalizeApplicants(companyId);
    }
}
