package org.example.gym_app.service;

import org.example.gym_app.model.Payment;
import org.example.gym_app.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class DashboardServiceTest {

    private DashboardService dashboardService;
    private PaymentRepository paymentRepository;
    private ReservationRepository reservationRepository;
    private SubscriptionRepository subscriptionRepository;
    private MemberRepository memberRepository;
    private PlanRepository planRepository;

    @BeforeEach
    public void setup() {
        paymentRepository = Mockito.mock(PaymentRepository.class);
        reservationRepository = Mockito.mock(ReservationRepository.class);
        subscriptionRepository = Mockito.mock(SubscriptionRepository.class);
        memberRepository = Mockito.mock(MemberRepository.class);
        planRepository = Mockito.mock(PlanRepository.class);

        dashboardService = new DashboardService();
        dashboardService.paymentRepository = paymentRepository;
        dashboardService.reservationRepository = reservationRepository;
        dashboardService.subscriptionRepository = subscriptionRepository;
        dashboardService.memberRepository = memberRepository;
        dashboardService.planRepository = planRepository;
    }

    @Test
    public void testRevenueByMonth() {
        Payment p = new Payment();
        p.setAmount(100);
        p.setPaidAt(LocalDateTime.now());
        when(paymentRepository.findAll()).thenReturn(List.of(p));

        var rev = dashboardService.revenueByMonth(LocalDateTime.now().getYear());
        assertNotNull(rev);
    }
}

