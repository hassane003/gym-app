-- Flyway migration: seed user accounts for dev/testing
INSERT INTO user_account (username, password_hash, role, enabled, created_at) VALUES
('admin', 'admin123', 'ROLE_ADMIN', TRUE, NOW()),
('coach1', 'coach123', 'ROLE_COACH', TRUE, NOW()),
('member1', 'member123', 'ROLE_MEMBER', TRUE, NOW());

-- Create corresponding member rows and link them to user accounts
INSERT INTO member (first_name, last_name, email, phone, date_of_birth, join_date, status, user_account_id) VALUES
('Admin', 'User', 'admin@example.com', '', '1980-01-01', NOW(), 'ACTIVE', (SELECT id FROM user_account WHERE username='admin')),
('Coach', 'One', 'coach1@example.com', '', '1985-01-01', NOW(), 'ACTIVE', (SELECT id FROM user_account WHERE username='coach1')),
('Member', 'One', 'member1@example.com', '', '1990-01-01', NOW(), 'ACTIVE', (SELECT id FROM user_account WHERE username='member1'));

