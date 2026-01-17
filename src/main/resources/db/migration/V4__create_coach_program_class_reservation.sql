-- Flyway migration: create coach, program, class_session, reservation and attendance tables
CREATE TABLE coach (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(50),
    specialty VARCHAR(255),
    bio TEXT,
    active_flag BOOLEAN
);

CREATE TABLE program (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    coach_id BIGINT,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    length_weeks INT,
    CONSTRAINT fk_program_coach FOREIGN KEY (coach_id) REFERENCES coach(id)
);

CREATE TABLE class_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    program_id BIGINT,
    coach_id BIGINT,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    capacity INT,
    location VARCHAR(255),
    status VARCHAR(50),
    CONSTRAINT fk_class_program FOREIGN KEY (program_id) REFERENCES program(id),
    CONSTRAINT fk_class_coach FOREIGN KEY (coach_id) REFERENCES coach(id)
);

CREATE TABLE reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_session_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    status VARCHAR(50), -- CONFIRMED / WAITLIST / CANCELLED
    waitlist_position INT,
    created_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    CONSTRAINT fk_reservation_class FOREIGN KEY (class_session_id) REFERENCES class_session(id),
    CONSTRAINT fk_reservation_member FOREIGN KEY (member_id) REFERENCES member(id)
);

CREATE TABLE attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_id BIGINT NOT NULL,
    attended BOOLEAN,
    recorded_at TIMESTAMP,
    notes TEXT,
    CONSTRAINT fk_attendance_reservation FOREIGN KEY (reservation_id) REFERENCES reservation(id)
);

