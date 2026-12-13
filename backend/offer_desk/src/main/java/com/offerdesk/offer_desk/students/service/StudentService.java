package com.offerdesk.offer_desk.students.service;

import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.applications.dto.StudentApplicationRequest;
import com.offerdesk.offer_desk.applications.service.StudentApplicationService;
import com.offerdesk.offer_desk.students.domain.StudentProfile;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.dto.StudentAccountResponse;
import com.offerdesk.offer_desk.students.dto.StudentProfileRequest;
import com.offerdesk.offer_desk.students.dto.StudentProfileResponse;
import com.offerdesk.offer_desk.students.repository.StudentProfileRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentUserRepository studentUserRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentApplicationService studentApplicationService;

    @Transactional(readOnly = true)
    public Optional<StudentUser> findStudentByUsername(String username) {
        return studentUserRepository.findByUsernameIgnoreCase(username);
    }

    @Transactional(readOnly = true)
    public StudentAccountResponse account(String username) {
        StudentUser student =
                findStudentByUsername(username)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED, "Unknown student"));
        return new StudentAccountResponse(
                student.getId(),
                student.getUsername(),
                "STUDENT",
                studentProfileRepository.existsByStudentUserId(student.getId()));
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(String username) {
        return studentProfileRepository
                .findByStudentUserUsernameIgnoreCase(username)
                .map(this::toResponse)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND, "Profile has not been created yet"));
    }

    @Transactional
    public StudentProfileResponse saveProfile(String username, StudentProfileRequest request) {
        StudentUser student =
                findStudentByUsername(username)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED, "Unknown student"));
        StudentProfile profile =
                studentProfileRepository
                        .findByStudentUserUsernameIgnoreCase(username)
                        .orElseGet(
                                () -> {
                                    StudentProfile created = new StudentProfile();
                                    created.setStudentUser(student);
                                    return created;
                                });
        String email = request.studentEmail().trim().toLowerCase(Locale.ROOT);
        String studentId = request.studentId().trim();

        boolean duplicateEmail =
                profile.getId() == null
                        ? studentProfileRepository.existsByStudentEmailIgnoreCase(email)
                        : studentProfileRepository.existsByStudentEmailIgnoreCaseAndIdNot(
                                email, profile.getId());
        boolean duplicateStudentId =
                profile.getId() == null
                        ? studentProfileRepository.existsByStudentIdIgnoreCase(studentId)
                        : studentProfileRepository.existsByStudentIdIgnoreCaseAndIdNot(
                                studentId, profile.getId());
        if (duplicateEmail || duplicateStudentId) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email or register number is already in use");
        }

        profile.setStudentName(request.studentName().trim());
        profile.setStudentEmail(email);
        profile.setStudentId(studentId);
        profile.setDepartment(request.department().trim());
        profile.setCgpa(request.cgpa());
        return toResponse(studentProfileRepository.save(profile));
    }

    @Transactional
    public ApplicationResponse apply(String username, Long companyId) {
        StudentProfile profile =
                studentProfileRepository
                        .findByStudentUserUsernameIgnoreCase(username)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.BAD_REQUEST,
                                                "Please create your profile before applying"));
        if (isIncomplete(profile)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please complete your profile before applying");
        }

        StudentApplicationRequest request =
                new StudentApplicationRequest(
                        profile.getStudentName(),
                        profile.getStudentEmail(),
                        profile.getStudentId(),
                        profile.getDepartment(),
                        profile.getCgpa());
        return studentApplicationService.apply(companyId, request);
    }

    private boolean isIncomplete(StudentProfile profile) {
        return isBlank(profile.getStudentName())
                || isBlank(profile.getStudentEmail())
                || isBlank(profile.getStudentId())
                || isBlank(profile.getDepartment())
                || profile.getCgpa() == null;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private StudentProfileResponse toResponse(StudentProfile profile) {
        return new StudentProfileResponse(
                profile.getStudentName(),
                profile.getStudentEmail(),
                profile.getStudentId(),
                profile.getDepartment(),
                profile.getCgpa());
    }
}
