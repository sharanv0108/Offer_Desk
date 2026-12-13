package com.offerdesk.offer_desk.drives.repository;

import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompanyDriveRepository extends JpaRepository<CompanyDrive, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select drive from CompanyDrive drive where drive.id = :id")
    java.util.Optional<CompanyDrive> findByIdForUpdate(@Param("id") Long id);
}
