package org.example.gym_app.dto;

public class PaymentCreateDTO {
    public Long memberId;
    public Long subscriptionId; // optional
    public Long amountCents;
    public String method; // CASH / CARD / TRANSFER
}

