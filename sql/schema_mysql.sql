-- =============================================================================
-- CSDL Hệ thống Quản lý Câu lạc bộ Sinh viên HUTECH (MySQL 8.0)
-- Nhóm 05 - Học phần Phát triển Ứng dụng với J2EE (COS141)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS hutech_club_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hutech_club_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    faculty VARCHAR(100),
    class_name VARCHAR(50),
    role VARCHAR(30) NOT NULL DEFAULT 'STUDENT',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS club_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    icon_class VARCHAR(60)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS clubs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    short_description VARCHAR(300) NOT NULL,
    description TEXT,
    category_id BIGINT NOT NULL,
    leader_id BIGINT,
    founded_date DATE,
    meeting_schedule VARCHAR(150),
    location VARCHAR(150),
    logo_theme VARCHAR(30) DEFAULT 'navy',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    membership_fee DECIMAL(12, 0) DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_club_category FOREIGN KEY (category_id) REFERENCES club_categories(id),
    CONSTRAINT fk_club_leader FOREIGN KEY (leader_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS memberships (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    club_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role_in_club VARCHAR(30) NOT NULL DEFAULT 'THANH_VIEN',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    motivation VARCHAR(500),
    review_note VARCHAR(300),
    joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME,
    CONSTRAINT uk_membership_club_user UNIQUE (club_id, user_id),
    CONSTRAINT fk_membership_club FOREIGN KEY (club_id) REFERENCES clubs(id),
    CONSTRAINT fk_membership_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    club_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    event_type VARCHAR(30) NOT NULL DEFAULT 'WORKSHOP',
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    location VARCHAR(180) NOT NULL,
    max_participants INT NOT NULL DEFAULT 100,
    training_points INT NOT NULL DEFAULT 5,
    status VARCHAR(20) NOT NULL DEFAULT 'UPCOMING',
    created_by BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_event_club FOREIGN KEY (club_id) REFERENCES clubs(id),
    CONSTRAINT fk_event_creator FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS event_registrations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'REGISTERED',
    registered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    checked_in_at DATETIME,
    feedback VARCHAR(400),
    CONSTRAINT uk_reg_event_user UNIQUE (event_id, user_id),
    CONSTRAINT fk_reg_event FOREIGN KEY (event_id) REFERENCES events(id),
    CONSTRAINT fk_reg_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fund_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    club_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount DECIMAL(14, 0) NOT NULL,
    title VARCHAR(180) NOT NULL,
    description VARCHAR(500),
    transaction_date DATE NOT NULL,
    recorded_by BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fund_club FOREIGN KEY (club_id) REFERENCES clubs(id),
    CONSTRAINT fk_fund_recorder FOREIGN KEY (recorded_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS announcements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    club_id BIGINT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    pinned BOOLEAN NOT NULL DEFAULT FALSE,
    created_by BIGINT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ann_club FOREIGN KEY (club_id) REFERENCES clubs(id),
    CONSTRAINT fk_ann_creator FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
