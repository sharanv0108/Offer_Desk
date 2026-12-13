-- Run once against the existing offer_desk_db before starting the updated backend.
-- This preserves admin_refresh_token and its existing admin refresh-token rows.

CREATE TABLE IF NOT EXISTS student_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(150) NOT NULL,
    password VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_student_users_username UNIQUE (username)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS student_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_user_id BIGINT NOT NULL,
    student_name VARCHAR(150) NULL,
    student_email VARCHAR(254) NULL,
    student_id VARCHAR(50) NOT NULL,
    register_number VARCHAR(50) NULL,
    department VARCHAR(100) NULL,
    cgpa DECIMAL(4, 2) NULL,
    phone VARCHAR(20) NULL,
    resume_url VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_student_profiles_user UNIQUE (student_user_id),
    CONSTRAINT uk_student_profiles_email UNIQUE (student_email),
    CONSTRAINT uk_student_profiles_student_id UNIQUE (student_id),
    CONSTRAINT uk_student_profiles_register_number UNIQUE (register_number),
    CONSTRAINT fk_student_profiles_user
        FOREIGN KEY (student_user_id) REFERENCES student_users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

ALTER TABLE admin_refresh_token
    MODIFY COLUMN admin_user_id BIGINT NULL,
    ADD COLUMN student_user_id BIGINT NULL,
    ADD CONSTRAINT fk_admin_refresh_token_student_user
        FOREIGN KEY (student_user_id) REFERENCES student_users (id) ON DELETE CASCADE,
    ADD CONSTRAINT chk_admin_refresh_token_owner CHECK (
        (admin_user_id IS NOT NULL AND student_user_id IS NULL)
        OR (admin_user_id IS NULL AND student_user_id IS NOT NULL)
    );

-- Student accounts can be created administratively through POST /api/admin/students,
-- which sets the configured initial password and creates a roll/register profile stub.
-- If inserting manually, use an individually generated BCrypt hash:
-- INSERT INTO student_users (username, password) VALUES ('unique-username', '<bcrypt-hash>');
