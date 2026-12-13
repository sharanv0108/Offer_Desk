package com.offerdesk.offer_desk.applications.domain;

import com.offerdesk.offer_desk.drives.domain.CompanyDrive;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(
        name = "drive_applications",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_drive_student_email",
                        columnNames = {"drive_id", "student_email"}))
@Getter
@Setter
@NoArgsConstructor
public class DriveApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drive_id", nullable = false)
    private CompanyDrive companyDrive;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_user_id")
    private StudentUser studentUser;

    @Column(name = "student_name", nullable = false, length = 150)
    private String studentName;

    @Column(name = "student_email", nullable = false, length = 254)
    private String studentEmail;

    @Column(name = "student_id", nullable = false, length = 50)
    private String studentId;

    @Column(name = "register_number", length = 50)
    private String registerNumber;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal cgpa;

    @Column(length = 20)
    private String phone;

    @Column(name = "resume_url", length = 500)
    private String resumeUrl;

    @CreationTimestamp
    @Column(name = "applied_at", nullable = false, updatable = false)
    private Instant appliedAt;
}
