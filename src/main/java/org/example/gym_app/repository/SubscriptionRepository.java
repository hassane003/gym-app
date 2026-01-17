package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.Subscription;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class SubscriptionRepository {

    @Inject
    private EntityManager em;

    public List<Subscription> findAll() {
        TypedQuery<Subscription> q = em.createQuery("SELECT s FROM Subscription s LEFT JOIN FETCH s.member LEFT JOIN FETCH s.plan", Subscription.class);
        return q.getResultList();
    }

    public Optional<Subscription> findById(Long id) {
        return Optional.ofNullable(em.find(Subscription.class, id));
    }

    public Subscription save(Subscription subscription) {
        em.getTransaction().begin();
        try {
            if (subscription.getId() == null) {
                em.persist(subscription);
            } else {
                subscription = em.merge(subscription);
            }
            em.getTransaction().commit();
            return subscription;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void delete(Subscription subscription) {
        em.getTransaction().begin();
        try {
            Subscription s = em.find(Subscription.class, subscription.getId());
            if (s != null) em.remove(s);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
