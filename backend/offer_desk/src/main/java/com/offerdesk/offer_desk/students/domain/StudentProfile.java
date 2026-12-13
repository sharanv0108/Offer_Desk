package com.offerdesk.offer_desk.students.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
        name = "student_profiles",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_student_profiles_user",
                    columnNames = "student_user_id"),
            @UniqueConstraint(
                    name = "uk_student_profiles_email",
                    columnNames = "student_email"),
            @UniqueConstraint(
                    name = "uk_student_profiles_student_id",
                    columnNames = "student_id"),
            @UniqueConstraint(
                    name = "uk_student_profiles_register_number",
                    columnNames = "register_number")
        })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "student_user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_student_profiles_user"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private StudentUser studentUser;

    @Column(name = "student_name", length = 150)
    private String studentName;

    @Column(name = "student_email", length = 254)
    private String studentEmail;

    @Column(name = "student_id", nullable = false, length = 50)
    private String studentId;

    @Column(name = "register_number", length = 50)
    private String registerNumber;

    @Column(length = 100)
    private String department;

    @Column(precision = 4, scale = 2)
    private BigDecimal cgpa;

    @Column(length = 20)
    private String phone;

    @Column(name = "resume_url", length = 500)
    private String resumeUrl;
}
