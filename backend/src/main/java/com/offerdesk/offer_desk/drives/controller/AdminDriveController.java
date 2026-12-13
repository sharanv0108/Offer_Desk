package com.offerdesk.offer_desk.drives.controller;

import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveRequest;
import com.offerdesk.offer_desk.drives.dto.CompanyDriveResponse;
import com.offerdesk.offer_desk.drives.service.AdminDriveService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/companies")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDriveController {

    private final AdminDriveService adminDriveService;

    @GetMapping
    public List<CompanyDriveResponse> listDrives() {
        return adminDriveService.listDrives();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyDriveResponse createDrive(@Valid @RequestBody CompanyDriveRequest request) {
        return adminDriveService.createDrive(request);
    }

    @PutMapping("/{companyId}")
    public CompanyDriveResponse updateDrive(
            @PathVariable Long companyId, @Valid @RequestBody CompanyDriveRequest request) {
        return adminDriveService.updateDrive(companyId, request);
    }

    @GetMapping("/{companyId}/applications")
    public List<ApplicationResponse> applicants(@PathVariable Long companyId) {
        return adminDriveService.applicants(companyId);
    }

    @DeleteMapping("/{companyId}/applications/{applicationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeApplicant(
            @PathVariable Long companyId, @PathVariable Long applicationId) {
        adminDriveService.removeApplicant(companyId, applicationId);
    }

    @PostMapping("/{companyId}/finalize")
    public CompanyDriveResponse finalizeApplicants(@PathVariable Long companyId) {
        return adminDriveService.finalizeApplicants(companyId);
    }
}
