-- GYM_APP Database Setup Script for MySQL/XAMPP
-- Run this script in phpMyAdmin or MySQL CLI

-- Create database
CREATE DATABASE IF NOT EXISTS gym_app CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gym_app;

-- The tables will be created automatically by Hibernate (hbm2ddl.auto=update)
-- This script just ensures the database exists

-- After first run, seed data will be inserted automatically by the application
-- Default users:
--   admin / admin123 (ROLE_ADMIN)
--   coach1 / coach123 (ROLE_COACH)
--   member1 / member123 (ROLE_MEMBER)

SELECT 'Database gym_app created successfully!' AS Status;

