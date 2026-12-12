package com.offerdesk.offer_desk.students.repository;

import com.offerdesk.offer_desk.students.domain.StudentProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    Optional<StudentProfile> findByStudentUserUsernameIgnoreCase(String username);

    boolean existsByStudentUserId(Long studentUserId);

    boolean existsByStudentEmailIgnoreCase(String studentEmail);

    boolean existsByStudentEmailIgnoreCaseAndIdNot(String studentEmail, Long id);

    boolean existsByStudentIdIgnoreCase(String studentId);

    boolean existsByStudentIdIgnoreCaseAndIdNot(String studentId, Long id);
}
