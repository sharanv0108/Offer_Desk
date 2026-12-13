package com.offerdesk.offer_desk.admin.service;

import com.offerdesk.offer_desk.admin.dto.AdminStudentCreateRequest;
import com.offerdesk.offer_desk.admin.dto.AdminStudentResponse;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.applications.domain.DriveApplication;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.common.BadRequestException;
import com.offerdesk.offer_desk.common.ConflictException;
import com.offerdesk.offer_desk.common.Department;
import com.offerdesk.offer_desk.common.NotFoundException;
import com.offerdesk.offer_desk.students.domain.StudentProfile;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.dto.StudentProfileRequest;
import com.offerdesk.offer_desk.students.repository.StudentProfileRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminStudentService {

    private final StudentUserRepository studentUserRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final AdminUserRepository adminUserRepository;
    private final DriveApplicationRepository driveApplicationRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.students.default-password:Student@12345}")
    private String defaultPassword;

    @Transactional(readOnly = true)
    public List<AdminStudentResponse> listStudents() {
        Map<Long, StudentProfile> profilesByUser =
                studentProfileRepository.findAll().stream()
                        .filter(profile -> profile.getStudentUser() != null)
                        .collect(
                                Collectors.toMap(
                                        profile -> profile.getStudentUser().getId(),
                                        Function.identity(),
                                        (first, second) -> first));
        return studentUserRepository.findAll().stream()
                .map(user -> toResponse(user, profilesByUser.get(user.getId())))
                .sorted(
                        Comparator.comparing(
                                        AdminStudentResponse::studentId,
                                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                                .thenComparing(AdminStudentResponse::id))
                .toList();
    }

    @Transactional
    public AdminStudentResponse create(AdminStudentCreateRequest request) {
        String studentId = request.studentId().trim();
        String registerNumber = request.registerNumber().trim();
        if (studentId.isEmpty() || registerNumber.isEmpty()) {
            throw new BadRequestException("Roll number and register number are required");
        }

        String username = studentId.toLowerCase(Locale.ROOT);
        if (adminUserRepository.findByUsernameIgnoreCase(username).isPresent()) {
            throw new ConflictException("Username is already in use by an admin account");
        }
        if (studentProfileRepository.existsByStudentIdIgnoreCase(studentId)) {
            throw new ConflictException("Roll number is already in use");
        }
        if (studentProfileRepository.existsByRegisterNumberIgnoreCase(registerNumber)) {
            throw new ConflictException("Register number is already in use");
        }

        StudentUser user = studentUserRepository.findByUsernameIgnoreCase(username).orElse(null);
        if (user == null) {
            user =
                    studentUserRepository.save(
                            StudentUser.builder()
                                    .username(username)
                                    .password(encodedDefaultPassword())
                                    .build());
        } else if (studentProfileRepository.existsByStudentUserId(user.getId())) {
            throw new ConflictException("Student already exists");
        }

        StudentProfile profile = new StudentProfile();
        profile.setStudentUser(user);
        profile.setStudentId(studentId);
        profile.setRegisterNumber(registerNumber);
        return toResponse(user, studentProfileRepository.save(profile));
    }

    @Transactional
    public AdminStudentResponse update(Long studentUserId, StudentProfileRequest request) {
        StudentUser user =
                studentUserRepository
                        .findById(studentUserId)
                        .orElseThrow(() -> new NotFoundException("Student not found"));
        StudentProfile profile =
                studentProfileRepository
                        .findByStudentUserId(studentUserId)
                        .orElseGet(
                                () -> {
                                    StudentProfile created = new StudentProfile();
                                    created.setStudentUser(user);
                                    return created;
                                });

        String email = request.studentEmail().trim().toLowerCase(Locale.ROOT);
        String studentId = request.studentId().trim();
        String registerNumber = request.registerNumber().trim();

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
        boolean duplicateRegisterNumber =
                profile.getId() == null
                        ? studentProfileRepository.existsByRegisterNumberIgnoreCase(registerNumber)
                        : studentProfileRepository.existsByRegisterNumberIgnoreCaseAndIdNot(
                                registerNumber, profile.getId());
        if (duplicateEmail || duplicateStudentId || duplicateRegisterNumber) {
            throw new ConflictException(
                    "Email, roll number, or register number is already in use");
        }

        profile.setStudentName(request.studentName().trim());
        profile.setStudentEmail(email);
        profile.setStudentId(studentId);
        profile.setRegisterNumber(registerNumber);
        profile.setDepartment(Department.canonical(request.department()));
        profile.setCgpa(request.cgpa());
        profile.setPhone(request.phone().trim());
        profile.setResumeUrl(request.resumeUrl().trim());
        StudentProfile saved = studentProfileRepository.save(profile);

        cascadeOpenApplications(saved);
        return toResponse(user, saved);
    }

    private void cascadeOpenApplications(StudentProfile profile) {
        List<DriveApplication> applications =
                driveApplicationRepository.findAllByStudentUserId(profile.getStudentUser().getId());
        List<DriveApplication> changed = new ArrayList<>();
        for (DriveApplication application : applications) {
            if (application.getCompanyDrive().isFinalized()) {
                continue;
            }
            application.setStudentName(profile.getStudentName());
            application.setStudentEmail(profile.getStudentEmail());
            application.setStudentId(profile.getStudentId());
            application.setRegisterNumber(profile.getRegisterNumber());
            application.setDepartment(profile.getDepartment());
            application.setCgpa(profile.getCgpa());
            application.setPhone(profile.getPhone());
            application.setResumeUrl(profile.getResumeUrl());
            changed.add(application);
        }
        if (!changed.isEmpty()) {
            driveApplicationRepository.saveAll(changed);
        }
    }

    private String encodedDefaultPassword() {
        if (defaultPassword == null || defaultPassword.length() < 8) {
            throw new IllegalStateException(
                    "app.admin.students.default-password must be at least 8 characters");
        }
        return passwordEncoder.encode(defaultPassword);
    }

    private AdminStudentResponse toResponse(StudentUser user, StudentProfile profile) {
        return new AdminStudentResponse(
                user.getId(),
                profile == null ? null : profile.getStudentId(),
                profile == null ? null : profile.getRegisterNumber(),
                profile == null ? null : profile.getStudentName(),
                profile == null ? null : profile.getStudentEmail(),
                profile == null ? null : profile.getDepartment(),
                profile == null ? null : profile.getCgpa(),
                profile == null ? null : profile.getPhone(),
                profile == null ? null : profile.getResumeUrl());
    }
}
