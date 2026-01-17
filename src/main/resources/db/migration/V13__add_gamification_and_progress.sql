-- Migration Flyway : Ajout fonctionnalités gamification et suivi progression
-- Date: 2026-01-11
-- Description: Ajoute tables pour body measurements, check-ins, points et badges

-- Table mesures corporelles
CREATE TABLE body_measurement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    measurement_date DATE NOT NULL,

    -- Mesures corporelles
    weight_kg DOUBLE,
    height_cm DOUBLE,
    bmi DOUBLE,
    body_fat_percentage DOUBLE,
    chest_cm DOUBLE,
    waist_cm DOUBLE,
    hips_cm DOUBLE,
    arm_cm DOUBLE,
    thigh_cm DOUBLE,
    calf_cm DOUBLE,

    -- Performance
    bench_press_max_kg DOUBLE,
    squat_max_kg DOUBLE,
    deadlift_max_kg DOUBLE,
    run_5km_minutes DOUBLE,
    vo2_max DOUBLE,

    -- Photos & notes
    photo_front_path VARCHAR(500),
    photo_side_path VARCHAR(500),
    photo_back_path VARCHAR(500),
    notes VARCHAR(1000),

    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,
    INDEX idx_member_date (member_id, measurement_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Mesures corporelles et progression physique';

-- Table check-ins / présences
CREATE TABLE checkin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    checkin_time DATETIME NOT NULL,
    checkout_time DATETIME,
    duration_minutes INT,
    location VARCHAR(255),
    notes VARCHAR(500),
    calories_burned INT,

    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,
    INDEX idx_member_checkin (member_id, checkin_time),
    INDEX idx_checkin_date (checkin_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Check-ins et présences membres';

-- Table points membres
CREATE TABLE member_points (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL UNIQUE,
    total_points INT NOT NULL DEFAULT 0,
    current_level VARCHAR(20) DEFAULT 'BRONZE',
    current_streak_days INT DEFAULT 0,
    best_streak_days INT DEFAULT 0,
    last_checkin_date DATETIME,
    total_checkins INT DEFAULT 0,
    total_workouts INT DEFAULT 0,
    total_courses_attended INT DEFAULT 0,

    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,
    INDEX idx_points (total_points DESC),
    INDEX idx_level (current_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Points et statistiques gamification';

-- Table badges membres
CREATE TABLE member_badge (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    badge_code VARCHAR(50) NOT NULL,
    badge_name VARCHAR(100) NOT NULL,
    badge_description VARCHAR(255),
    badge_icon VARCHAR(20),
    unlocked_at DATETIME NOT NULL,
    points_awarded INT DEFAULT 0,

    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,
    INDEX idx_member_badges (member_id, unlocked_at),
    UNIQUE KEY uk_member_badge (member_id, badge_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Badges débloqués par les membres';

-- Insérer quelques badges prédéfinis pour référence
INSERT INTO member_badge (member_id, badge_code, badge_name, badge_description, badge_icon, unlocked_at, points_awarded)
SELECT id, 'WELCOME', 'Bienvenue', 'Premier check-in', '👋', NOW(), 10
FROM member
LIMIT 0; -- Pas d'insertion réelle, juste structure d'exemple

