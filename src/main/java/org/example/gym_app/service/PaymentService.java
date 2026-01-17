package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.Payment;
import org.example.gym_app.model.Subscription;
import org.example.gym_app.repository.PaymentRepository;
import org.example.gym_app.repository.SubscriptionRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PaymentService {

    @Inject
    PaymentRepository paymentRepository;

    @Inject
    SubscriptionRepository subscriptionRepository;

    public List<Payment> listAll() {
        return paymentRepository.findAll();
    }

    public Optional<Payment> findById(Long id) {
        return paymentRepository.findById(id);
    }

    public Optional<Payment> create(Long subscriptionId, double amount, String method, String reference) {
        Optional<Subscription> sOpt = subscriptionRepository.findById(subscriptionId);
        if (sOpt.isEmpty()) return Optional.empty();
        Payment p = new Payment();
        p.setSubscription(sOpt.get());
        p.setAmount(amount);
        p.setPaymentMethod(method);
        p.setReference(reference);
        p.setPaymentDate(LocalDate.now());
        p.setPaidAt(LocalDateTime.now());
        Payment saved = paymentRepository.save(p);
        return Optional.of(saved);
    }
}
