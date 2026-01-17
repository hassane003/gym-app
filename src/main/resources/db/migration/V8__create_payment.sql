-- Flyway migration: create payment table
CREATE TABLE IF NOT EXISTS payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT,
    amount DOUBLE,
    method VARCHAR(50),
    reference VARCHAR(255),
    paid_at TIMESTAMP,
    CONSTRAINT fk_payment_member FOREIGN KEY (member_id) REFERENCES member(id)
);

