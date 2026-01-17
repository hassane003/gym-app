-- Flyway migration: create plan table
CREATE TABLE plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price_cents BIGINT NOT NULL,
    duration_days INT NOT NULL,
    access VARCHAR(255),
    active_flag BOOLEAN
);

