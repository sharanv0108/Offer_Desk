package com.offerdesk.offer_desk.students.service;

import com.offerdesk.offer_desk.applications.dto.ApplicationResponse;
import com.offerdesk.offer_desk.applications.dto.StudentApplicationRequest;
import com.offerdesk.offer_desk.applications.service.StudentApplicationService;
import com.offerdesk.offer_desk.common.exception.BadRequestException;
import com.offerdesk.offer_desk.common.exception.ConflictException;
import com.offerdesk.offer_desk.common.Department;
import com.offerdesk.offer_desk.common.exception.NotFoundException;
import com.offerdesk.offer_desk.common.TextNormalizer;
import com.offerdesk.offer_desk.common.exception.UnauthorizedException;
import com.offerdesk.offer_desk.logging.AuditEvent;
import com.offerdesk.offer_desk.logging.AuditLogger;
import com.offerdesk.offer_desk.logging.AuditOutcome;
import com.offerdesk.offer_desk.logging.AuditReason;
import com.offerdesk.offer_desk.logging.AuditRole;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentUserRepository studentUserRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentApplicationService studentApplicationService;
    private final AuditLogger auditLogger;

    @Transactional(readOnly = true)
    public Optional<StudentUser> findStudentByUsername(String username) {
        return studentUserRepository.findByUsernameIgnoreCase(username);
    }

    @Transactional(readOnly = true)
    public StudentAccountResponse account(String username) {
        StudentUser student =
                findStudentByUsername(username)
                        .orElseThrow(() -> new UnauthorizedException("Unknown student"));
        boolean profileComplete =
                studentProfileRepository
                        .findByStudentUserUsernameIgnoreCase(student.getUsername())
                        .map(profile -> !isIncomplete(profile))
                        .orElse(false);
        return new StudentAccountResponse(
                student.getId(), student.getUsername(), "STUDENT", profileComplete);
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(String username) {
        return studentProfileRepository
                .findByStudentUserUsernameIgnoreCase(username)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Profile has not been created yet"));
    }

    @Transactional
    public StudentProfileResponse saveProfile(String username, StudentProfileRequest request) {
        StudentUser student =
                findStudentByUsername(username)
                        .orElseThrow(() -> new UnauthorizedException("Unknown student"));
        StudentProfile profile =
                studentProfileRepository
                        .findByStudentUserUsernameIgnoreCase(username)
                        .orElseGet(
                                () -> {
                                    StudentProfile created = new StudentProfile();
                                    created.setStudentUser(student);
                                    return created;
                                });
        boolean creating = profile.getId() == null;
        String email = request.studentEmail().trim().toLowerCase(Locale.ROOT);
        String studentId = TextNormalizer.upper(request.studentId());
        String registerNumber = request.registerNumber().trim();

        // Roll and register numbers are locked once the placement office or the student sets them.
        if (profile.getId() != null) {
            if (hasText(profile.getStudentId())) {
                if (!profile.getStudentId().equalsIgnoreCase(studentId)) {
                    rejectProfile(student.getId(), AuditReason.PROFILE_FIELD_LOCKED);
                    throw new BadRequestException("Roll number cannot be changed");
                }
                studentId = profile.getStudentId();
            }
            if (hasText(profile.getRegisterNumber())) {
                if (!profile.getRegisterNumber().equalsIgnoreCase(registerNumber)) {
                    rejectProfile(student.getId(), AuditReason.PROFILE_FIELD_LOCKED);
                    throw new BadRequestException("Register number cannot be changed");
                }
                registerNumber = profile.getRegisterNumber();
            }
        }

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
            rejectProfile(student.getId(), AuditReason.DUPLICATE_PROFILE_FIELDS);
            throw new ConflictException(
                    "Email, roll number, or register number is already in use");
        }

        profile.setStudentName(TextNormalizer.upper(request.studentName()));
        profile.setStudentEmail(email);
        profile.setStudentId(studentId);
        profile.setRegisterNumber(registerNumber);
        profile.setDepartment(Department.canonical(request.department()));
        profile.setCgpa(request.cgpa());
        profile.setPhone(request.phone().trim());
        profile.setResumeUrl(request.resumeUrl().trim());
        StudentProfileResponse response = toResponse(studentProfileRepository.save(profile));
        auditLogger.successAfterCommit(
                creating ? AuditEvent.STUDENT_PROFILE_CREATED : AuditEvent.STUDENT_PROFILE_UPDATED,
                student.getId(),
                AuditRole.STUDENT,
                student.getId(),
                null,
                null,
                null);
        return response;
    }

    @Transactional
    public ApplicationResponse apply(String username, Long companyId) {
        StudentUser student =
                findStudentByUsername(username)
                        .orElseThrow(() -> new UnauthorizedException("Unknown student"));
        StudentProfile profile =
                studentProfileRepository
                        .findByStudentUserUsernameIgnoreCase(username)
                        .orElse(null);
        if (profile == null || isIncomplete(profile)) {
            rejectApplication(student.getId(), companyId);
            throw new BadRequestException(
                    profile == null
                            ? "Please create your profile before applying"
                            : "Please complete your profile before applying");
        }

        StudentApplicationRequest request =
                new StudentApplicationRequest(
                        profile.getStudentName(),
                        profile.getStudentEmail(),
                        profile.getStudentId(),
                        profile.getRegisterNumber(),
                        profile.getDepartment(),
                        profile.getCgpa(),
                        profile.getPhone(),
                        profile.getResumeUrl());
        return studentApplicationService.apply(companyId, request, student);
    }

    private void rejectProfile(Long studentId, AuditReason reason) {
        auditLogger.record(
                AuditEvent.STUDENT_PROFILE_REJECTED,
                AuditOutcome.FAILURE,
                studentId,
                AuditRole.STUDENT,
                studentId,
                null,
                null,
                null,
                reason);
    }

    private void rejectApplication(Long studentId, Long driveId) {
        auditLogger.record(
                AuditEvent.APPLICATION_REJECTED,
                AuditOutcome.FAILURE,
                studentId,
                AuditRole.STUDENT,
                null,
                driveId,
                null,
                null,
                AuditReason.INCOMPLETE_PROFILE);
    }

    private boolean isIncomplete(StudentProfile profile) {
        return isBlank(profile.getStudentName())
                || isBlank(profile.getStudentEmail())
                || isBlank(profile.getStudentId())
                || isBlank(profile.getRegisterNumber())
                || isBlank(profile.getDepartment())
                || profile.getCgpa() == null
                || isBlank(profile.getPhone())
                || isBlank(profile.getResumeUrl());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private StudentProfileResponse toResponse(StudentProfile profile) {
        return new StudentProfileResponse(
                profile.getStudentName(),
                profile.getStudentEmail(),
                profile.getStudentId(),
                profile.getRegisterNumber(),
                profile.getDepartment(),
                profile.getCgpa(),
                profile.getPhone(),
                profile.getResumeUrl());
    }
}
