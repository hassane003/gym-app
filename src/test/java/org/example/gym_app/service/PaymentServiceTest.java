package org.example.gym_app.service;

import org.example.gym_app.model.Subscription;
import org.example.gym_app.model.Payment;
import org.example.gym_app.repository.SubscriptionRepository;
import org.example.gym_app.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class PaymentServiceTest {

    private PaymentService paymentService;
    private PaymentRepository paymentRepository;
    private SubscriptionRepository subscriptionRepository;

    @BeforeEach
    public void setup() {
        paymentRepository = Mockito.mock(PaymentRepository.class);
        subscriptionRepository = Mockito.mock(SubscriptionRepository.class);
        paymentService = new PaymentService();
        paymentService.paymentRepository = paymentRepository;
        paymentService.subscriptionRepository = subscriptionRepository;
    }

    @Test
    public void testCreatePayment() {
        Subscription s = new Subscription(); s.setId(1L);
        when(subscriptionRepository.findById(1L)).thenReturn(Optional.of(s));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv->inv.getArgument(0));

        Optional<Payment> p = paymentService.create(1L, 50.0, "CASH", "ref123");
        assertTrue(p.isPresent());
        assertEquals(50.0, p.get().getAmount());
    }
}
