package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.Payment;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PaymentRepository {

    @Inject
    private EntityManager em;

    public List<Payment> findAll() {
        TypedQuery<Payment> q = em.createQuery("SELECT p FROM Payment p LEFT JOIN FETCH p.subscription s LEFT JOIN FETCH s.member LEFT JOIN FETCH s.plan", Payment.class);
        return q.getResultList();
    }

    public Optional<Payment> findById(Long id) {
        return Optional.ofNullable(em.find(Payment.class, id));
    }

    public Payment save(Payment payment) {
        em.getTransaction().begin();
        try {
            if (payment.getId() == null) {
                em.persist(payment);
            } else {
                payment = em.merge(payment);
            }
            em.getTransaction().commit();
            return payment;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
