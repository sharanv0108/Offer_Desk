package com.offerdesk.offer_desk.students.controller;

import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.students.dto.StudentAccountResponse;
import com.offerdesk.offer_desk.students.dto.StudentProfileRequest;
import com.offerdesk.offer_desk.students.dto.StudentProfileResponse;
import com.offerdesk.offer_desk.students.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/me")
    public StudentAccountResponse me(Authentication authentication) {
        return studentService.account(authentication.getName());
    }

    @GetMapping("/profile")
    public StudentProfileResponse getProfile(Authentication authentication) {
        return studentService.getProfile(authentication.getName());
    }

    @PutMapping("/profile")
    public StudentProfileResponse saveProfile(
            Authentication authentication, @Valid @RequestBody StudentProfileRequest request) {
        return studentService.saveProfile(authentication.getName(), request);
    }

    @PostMapping("/companies/{companyId}/apply")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(
            Authentication authentication, @PathVariable Long companyId) {
        return studentService.apply(authentication.getName(), companyId);
    }
}
