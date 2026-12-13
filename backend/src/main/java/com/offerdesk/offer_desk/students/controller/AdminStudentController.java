package com.offerdesk.offer_desk.students.controller;

import com.offerdesk.offer_desk.students.dto.AdminStudentCreateRequest;
import com.offerdesk.offer_desk.students.dto.AdminStudentResponse;
import com.offerdesk.offer_desk.students.service.AdminStudentService;
import com.offerdesk.offer_desk.students.dto.StudentProfileRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/students")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminStudentController {

    private final AdminStudentService adminStudentService;

    @GetMapping
    public List<AdminStudentResponse> listStudents() {
        return adminStudentService.listStudents();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminStudentResponse createStudent(
            @Valid @RequestBody AdminStudentCreateRequest request) {
        return adminStudentService.create(request);
    }

    @PutMapping("/{studentUserId}")
    public AdminStudentResponse updateStudent(
            @PathVariable Long studentUserId,
            @Valid @RequestBody StudentProfileRequest request) {
        return adminStudentService.update(studentUserId, request);
    }
}
