-- Flyway migration: create user_account table
CREATE TABLE IF NOT EXISTS user_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(100),
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP
);

-- add foreign key column to member table
ALTER TABLE member ADD COLUMN user_account_id BIGINT;
ALTER TABLE member ADD CONSTRAINT fk_member_user_account FOREIGN KEY (user_account_id) REFERENCES user_account(id);

