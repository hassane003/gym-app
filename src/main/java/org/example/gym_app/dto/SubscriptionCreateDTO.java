package org.example.gym_app.dto;

import java.time.LocalDate;

public class SubscriptionCreateDTO {
    public Long memberId;
    public Long planId;
    public LocalDate startDate;
    public Boolean autoRenew;
}

