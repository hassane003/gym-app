-- Flyway migration: create course, reservation and waitlist tables
CREATE TABLE IF NOT EXISTS course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255),
    room VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    coach_id BIGINT,
    capacity INT,
    CONSTRAINT fk_course_coach FOREIGN KEY (coach_id) REFERENCES coach(id)
);

CREATE TABLE IF NOT EXISTS reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT,
    member_id BIGINT,
    reserved_at TIMESTAMP,
    status VARCHAR(50),
    CONSTRAINT fk_reservation_course FOREIGN KEY (course_id) REFERENCES course(id),
    CONSTRAINT fk_reservation_member FOREIGN KEY (member_id) REFERENCES member(id)
);

CREATE TABLE IF NOT EXISTS waitlist_entry (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT,
    member_id BIGINT,
    created_at TIMESTAMP,
    CONSTRAINT fk_waitlist_course FOREIGN KEY (course_id) REFERENCES course(id),
    CONSTRAINT fk_waitlist_member FOREIGN KEY (member_id) REFERENCES member(id)
);

