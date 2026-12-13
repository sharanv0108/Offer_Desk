package com.offerdesk.offer_desk.applications.repository;

import com.offerdesk.offer_desk.applications.domain.DriveApplication;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DriveApplicationRepository extends JpaRepository<DriveApplication, Long> {

    List<DriveApplication> findAllByCompanyDriveIdOrderByAppliedAtAsc(Long companyId);
    long countByCompanyDriveId(Long companyId);

    @Query(
            """
            select (count(application) > 0) from DriveApplication application
            where application.companyDrive.id = :companyId
            and (lower(application.studentEmail) = lower(:email)
                 or lower(application.studentId) = lower(:studentId))
            """)
    boolean existsDuplicate(
            @Param("companyId") Long companyId,
            @Param("email") String email,
            @Param("studentId") String studentId);
}