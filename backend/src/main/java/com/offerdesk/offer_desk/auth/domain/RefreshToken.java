package com.offerdesk.offer_desk.auth.domain;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

// One row per login session, owned by exactly one admin or student account.
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "admin_refresh_token")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne
    @JoinColumn(name = "admin_user_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private AdminUser adminUser;

    @ManyToOne
    @JoinColumn(
            name = "student_user_id",
            foreignKey = @ForeignKey(name = "fk_admin_refresh_token_student_user"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private StudentUser studentUser;

    @Column(nullable = false)
    private Instant expiryDate;
}
