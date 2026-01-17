-- Flyway migration: create subscription and payment tables
CREATE TABLE subscription (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    start_date DATE,
    end_date DATE,
    auto_renew BOOLEAN,
    status VARCHAR(50),
    CONSTRAINT fk_subscription_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_subscription_plan FOREIGN KEY (plan_id) REFERENCES plan(id)
);

CREATE TABLE payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    subscription_id BIGINT,
    amount_cents BIGINT,
    currency VARCHAR(10),
    method VARCHAR(50),
    provider_reference VARCHAR(255),
    paid_at TIMESTAMP,
    status VARCHAR(50),
    CONSTRAINT fk_payment_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_payment_subscription FOREIGN KEY (subscription_id) REFERENCES subscription(id)
);

