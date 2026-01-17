-- Flyway migration: create coach, program and member_program tables
CREATE TABLE IF NOT EXISTS coach (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    specialty VARCHAR(255),
    available BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS program (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255),
    objective VARCHAR(255),
    description VARCHAR(2000)
);

CREATE TABLE IF NOT EXISTS member_program (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT,
    program_id BIGINT,
    coach_id BIGINT,
    assigned_at DATE,
    progress_notes VARCHAR(2000),
    CONSTRAINT fk_member_program_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_member_program_program FOREIGN KEY (program_id) REFERENCES program(id),
    CONSTRAINT fk_member_program_coach FOREIGN KEY (coach_id) REFERENCES coach(id)
);

