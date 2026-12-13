-- Run once when upgrading a database created before register numbers and the admin
-- student directory existed. Fresh databases are created by JPA ddl-auto.

-- 1. Allow pending profile stubs (roll/register only) and add the register number.
-- Hibernate ddl-auto=update does not reliably relax NOT NULL columns, so run this once
-- if Add Student fails with a generic 500 while creating a stub profile.
ALTER TABLE student_profiles
    MODIFY COLUMN student_name VARCHAR(150) NULL,
    MODIFY COLUMN student_email VARCHAR(254) NULL,
    MODIFY COLUMN department VARCHAR(100) NULL,
    MODIFY COLUMN cgpa DECIMAL(4, 2) NULL;

-- Add register_number if upgrading from a schema that never had it.
-- Ignore the error if the column already exists.
-- ALTER TABLE student_profiles ADD COLUMN register_number VARCHAR(50) NULL AFTER student_id;

ALTER TABLE student_profiles
    MODIFY COLUMN register_number VARCHAR(50) NULL;

-- 2. Ensure roll and register each have their own unique index.
-- Older DBs sometimes attached uk_student_profiles_register_number to student_id by mistake.
ALTER TABLE student_profiles
    DROP INDEX uk_student_profiles_register_number;

ALTER TABLE student_profiles
    ADD CONSTRAINT uk_student_profiles_register_number UNIQUE (register_number);

-- 3. Link applications to their student account and denormalize the register number.
ALTER TABLE drive_applications
    ADD COLUMN register_number VARCHAR(50) NULL AFTER student_id,
    ADD COLUMN student_user_id BIGINT NULL AFTER drive_id,
    ADD CONSTRAINT fk_drive_applications_student_user
        FOREIGN KEY (student_user_id) REFERENCES student_users (id);

-- 4. Normalize legacy department names to the catalog.
UPDATE student_profiles
SET department = CASE department
    WHEN 'Computer Science' THEN 'CSE'
    WHEN 'Information Technology' THEN 'IT'
    WHEN 'Electronics and Communication Engineering' THEN 'ECE'
    WHEN 'Electrical and Electronics Engineering' THEN 'EEE'
    WHEN 'Civil Engineering' THEN 'Civil'
    WHEN 'Mechanical Engineering' THEN 'Mech'
    ELSE department
END
WHERE department IN (
    'Computer Science',
    'Information Technology',
    'Electronics and Communication Engineering',
    'Electrical and Electronics Engineering',
    'Civil Engineering',
    'Mechanical Engineering'
);

UPDATE drive_applications
SET department = CASE department
    WHEN 'Computer Science' THEN 'CSE'
    WHEN 'Information Technology' THEN 'IT'
    WHEN 'Electronics and Communication Engineering' THEN 'ECE'
    WHEN 'Electrical and Electronics Engineering' THEN 'EEE'
    WHEN 'Civil Engineering' THEN 'Civil'
    WHEN 'Mechanical Engineering' THEN 'Mech'
    ELSE department
END
WHERE department IN (
    'Computer Science',
    'Information Technology',
    'Electronics and Communication Engineering',
    'Electrical and Electronics Engineering',
    'Civil Engineering',
    'Mechanical Engineering'
);

UPDATE drive_eligible_departments
SET department = CASE department
    WHEN 'Computer Science' THEN 'CSE'
    WHEN 'Information Technology' THEN 'IT'
    WHEN 'Electronics and Communication Engineering' THEN 'ECE'
    WHEN 'Electrical and Electronics Engineering' THEN 'EEE'
    WHEN 'Civil Engineering' THEN 'Civil'
    WHEN 'Mechanical Engineering' THEN 'Mech'
    ELSE department
END
WHERE department IN (
    'Computer Science',
    'Information Technology',
    'Electronics and Communication Engineering',
    'Electrical and Electronics Engineering',
    'Civil Engineering',
    'Mechanical Engineering'
);

-- 5. Backfill applications by email first, then by roll number for anything still unlinked.
UPDATE drive_applications application
JOIN student_profiles profile
    ON LOWER(profile.student_email) = LOWER(application.student_email)
SET application.register_number =
        COALESCE(application.register_number, profile.register_number),
    application.student_user_id =
        COALESCE(application.student_user_id, profile.student_user_id)
WHERE application.register_number IS NULL OR application.student_user_id IS NULL;

UPDATE drive_applications application
JOIN student_profiles profile
    ON LOWER(profile.student_id) = LOWER(application.student_id)
SET application.register_number =
        COALESCE(application.register_number, profile.register_number),
    application.student_user_id =
        COALESCE(application.student_user_id, profile.student_user_id)
WHERE application.register_number IS NULL OR application.student_user_id IS NULL;
