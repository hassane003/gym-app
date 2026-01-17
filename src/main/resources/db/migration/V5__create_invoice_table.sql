-- Flyway migration: create invoice table
CREATE TABLE invoice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    amount_cents BIGINT NOT NULL,
    currency VARCHAR(10) DEFAULT 'EUR',
    issued_at TIMESTAMP,
    due_at DATE,
    paid BOOLEAN DEFAULT FALSE,
    invoice_pdf_path VARCHAR(1024),
    payment_id BIGINT,
    CONSTRAINT fk_invoice_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_invoice_payment FOREIGN KEY (payment_id) REFERENCES payment(id)
);

