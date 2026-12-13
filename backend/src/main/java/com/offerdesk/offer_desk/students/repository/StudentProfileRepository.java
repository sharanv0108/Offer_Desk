package com.offerdesk.offer_desk.students.repository;

import com.offerdesk.offer_desk.students.domain.StudentProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    Optional<StudentProfile> findByStudentUserUsernameIgnoreCase(String username);

    Optional<StudentProfile> findByStudentUserId(Long studentUserId);

    boolean existsByStudentUserId(Long studentUserId);

    boolean existsByStudentEmailIgnoreCase(String studentEmail);

    boolean existsByStudentEmailIgnoreCaseAndIdNot(String studentEmail, Long id);

    boolean existsByStudentIdIgnoreCase(String studentId);

    boolean existsByStudentIdIgnoreCaseAndIdNot(String studentId, Long id);

    boolean existsByRegisterNumberIgnoreCase(String registerNumber);

    boolean existsByRegisterNumberIgnoreCaseAndIdNot(String registerNumber, Long id);
}
