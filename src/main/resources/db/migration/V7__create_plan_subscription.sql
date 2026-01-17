-- Flyway migration: create plan and subscription tables
CREATE TABLE IF NOT EXISTS plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    duration_days INT,
    price DOUBLE,
    access_features VARCHAR(1024)
);

CREATE TABLE IF NOT EXISTS subscription (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    start_date DATE,
    end_date DATE,
    status VARCHAR(50),
    auto_renew BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_subscription_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_subscription_plan FOREIGN KEY (plan_id) REFERENCES plan(id)
);

