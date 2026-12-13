package com.offerdesk.offer_desk.students.repository;

import com.offerdesk.offer_desk.students.domain.StudentUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentUserRepository extends JpaRepository<StudentUser, Long> {

    Optional<StudentUser> findByUsernameIgnoreCase(String username);
}
