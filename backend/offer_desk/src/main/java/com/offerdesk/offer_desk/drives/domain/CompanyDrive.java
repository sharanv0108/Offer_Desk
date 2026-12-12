package com.offerdesk.offer_desk.drives.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "company_drives")
@Getter
@Setter
@NoArgsConstructor
public class CompanyDrive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(nullable = false, length = 120)
    private String role;

    @Column(nullable = false, length = 3000)
    private String description;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(name = "salary_package", nullable = false, length = 100)
    private String salaryPackage;

    @Column(name = "application_deadline", nullable = false)
    private LocalDate applicationDeadline;

    @Column(name = "minimum_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minimumCgpa;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "drive_eligible_departments", joinColumns = @JoinColumn(name = "drive_id"))
    @Column(name = "department", nullable = false, length = 100)
    @OrderColumn(name = "display_order")
    private List<String> eligibleDepartments = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "drive_eligibility_criteria", joinColumns = @JoinColumn(name = "drive_id"))
    @Column(name = "criterion", nullable = false, length = 300)
    @OrderColumn(name = "display_order")
    private List<String> eligibilityCriteria = new ArrayList<>();

    @Column(nullable = false)
    private boolean finalized;

    @Column(name = "finalized_at")
    private Instant finalizedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
