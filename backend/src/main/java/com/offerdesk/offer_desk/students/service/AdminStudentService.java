package com.offerdesk.offer_desk.students.service;

import com.offerdesk.offer_desk.students.dto.AdminStudentCreateRequest;
import com.offerdesk.offer_desk.students.dto.AdminStudentResponse;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.applications.domain.DriveApplication;
import com.offerdesk.offer_desk.applications.repository.DriveApplicationRepository;
import com.offerdesk.offer_desk.common.exception.BadRequestException;
import com.offerdesk.offer_desk.common.exception.ConflictException;
import com.offerdesk.offer_desk.common.Department;
import com.offerdesk.offer_desk.common.exception.NotFoundException;
import com.offerdesk.offer_desk.common.TextNormalizer;
import com.offerdesk.offer_desk.logging.AuditActorResolver;
import com.offerdesk.offer_desk.logging.AuditEvent;
import com.offerdesk.offer_desk.logging.AuditLogger;
import com.offerdesk.offer_desk.logging.AuditOutcome;
import com.offerdesk.offer_desk.logging.AuditReason;
import com.offerdesk.offer_desk.students.domain.StudentProfile;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.dto.StudentProfileRequest;
import com.offerdesk.offer_desk.students.repository.StudentProfileRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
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
    private final AuditLogger auditLogger;
    private final AuditActorResolver auditActorResolver;

    @Transactional(readOnly = true)
    public List<AdminStudentResponse> listStudents() {
        // Directory only includes accounts that have a roll/register profile stub or full profile.
        // Bare login seeds without a profile are kept out of this table.
        return studentProfileRepository.findAll().stream()
                .filter(profile -> profile.getStudentUser() != null)
                .filter(profile -> hasText(profile.getStudentId()))
                .map(profile -> toResponse(profile.getStudentUser(), profile))
                .sorted(
                        Comparator.comparing(
                                        AdminStudentResponse::studentId,
                                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                                .thenComparing(AdminStudentResponse::id))
                .toList();
    }

    @Transactional
    public AdminStudentResponse create(AdminStudentCreateRequest request) {
        String studentId = TextNormalizer.upper(request.studentId());
        String registerNumber = request.registerNumber().trim();
        if (studentId.isEmpty() || registerNumber.isEmpty()) {
            throw new BadRequestException("Roll number and register number are required");
        }

        String username = studentId.toLowerCase(Locale.ROOT);
        if (adminUserRepository.findByUsernameIgnoreCase(username).isPresent()) {
            rejectAccount(null);
            throw new ConflictException("Username is already in use by an admin account");
        }
        if (studentProfileRepository.existsByStudentIdIgnoreCase(studentId)) {
            rejectAccount(null);
            throw new ConflictException("Roll number is already in use");
        }
        if (studentProfileRepository.existsByRegisterNumberIgnoreCase(registerNumber)) {
            rejectAccount(null);
            throw new ConflictException("Register number is already in use");
        }

        StudentUser user = studentUserRepository.findByUsernameIgnoreCase(username).orElse(null);
        if (user == null) {
            user =
                    studentUserRepository.save(
                            StudentUser.builder()
                                    .username(username)
                                    .password(passwordEncoder.encode(registerNumber))
                                    .build());
        } else if (studentProfileRepository.existsByStudentUserId(user.getId())) {
            rejectAccount(user.getId());
            throw new ConflictException("Student already exists");
        } else {
            // Linked account without a profile: login credentials follow roll/register numbers.
            user.setPassword(passwordEncoder.encode(registerNumber));
            user = studentUserRepository.save(user);
        }

        StudentProfile profile = new StudentProfile();
        profile.setStudentUser(user);
        profile.setStudentId(studentId);
        profile.setRegisterNumber(registerNumber);
        AdminStudentResponse response = toResponse(user, studentProfileRepository.save(profile));
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.successAfterCommit(
                AuditEvent.STUDENT_ACCOUNT_CREATED,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                response.id(),
                null,
                null,
                null);
        return response;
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
        String studentId = TextNormalizer.upper(request.studentId());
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
            rejectAccount(studentUserId);
            throw new ConflictException(
                    "Email, roll number, or register number is already in use");
        }

        String newUsername = studentId.toLowerCase(Locale.ROOT);
        boolean usernameChanged = !newUsername.equalsIgnoreCase(user.getUsername());
        boolean registerNumberChanged =
                !registerNumber.equalsIgnoreCase(profile.getRegisterNumber());
        if (usernameChanged) {
            if (adminUserRepository.findByUsernameIgnoreCase(newUsername).isPresent()) {
                rejectAccount(studentUserId);
                throw new ConflictException("Username is already in use by an admin account");
            }
            Long currentUserId = user.getId();
            boolean takenByAnotherStudent =
                    studentUserRepository
                            .findByUsernameIgnoreCase(newUsername)
                            .filter(other -> !other.getId().equals(currentUserId))
                            .isPresent();
            if (takenByAnotherStudent) {
                rejectAccount(studentUserId);
                throw new ConflictException("Roll number is already in use");
            }
            user.setUsername(newUsername);
        }
        if (registerNumberChanged) {
            user.setPassword(passwordEncoder.encode(registerNumber));
        }
        if (usernameChanged || registerNumberChanged) {
            studentUserRepository.save(user);
        }

        profile.setStudentName(TextNormalizer.upper(request.studentName()));
        profile.setStudentEmail(email);
        profile.setStudentId(studentId);
        profile.setRegisterNumber(registerNumber);
        profile.setDepartment(Department.canonical(request.department()));
        profile.setCgpa(request.cgpa());
        profile.setPhone(request.phone().trim());
        profile.setResumeUrl(request.resumeUrl().trim());
        StudentProfile saved = studentProfileRepository.save(profile);

        cascadeOpenApplications(saved);
        AdminStudentResponse response = toResponse(user, saved);
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.successAfterCommit(
                AuditEvent.STUDENT_ACCOUNT_UPDATED,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                response.id(),
                null,
                null,
                null);
        return response;
    }

    private void rejectAccount(Long targetId) {
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.record(
                AuditEvent.STUDENT_ACCOUNT_REJECTED,
                AuditOutcome.FAILURE,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                targetId,
                null,
                null,
                null,
                AuditReason.DUPLICATE_ACCOUNT);
    }

    private void cascadeOpenApplications(StudentProfile profile) {
        List<DriveApplication> applications =
                driveApplicationRepository.findAllByStudentUserId(profile.getStudentUser().getId());
        List<DriveApplication> changed = new ArrayList<>();
        for (DriveApplication application : applications) {
            if (application.getCompanyDrive().isFinalized()) {
                continue;
            }
            application.setStudentName(TextNormalizer.upper(profile.getStudentName()));
            application.setStudentEmail(profile.getStudentEmail());
            application.setStudentId(TextNormalizer.upper(profile.getStudentId()));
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

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
