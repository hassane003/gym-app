package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.Coach;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CoachRepository {

    @Inject
    private EntityManager em;

    public List<Coach> findAll() {
        TypedQuery<Coach> q = em.createQuery("SELECT c FROM Coach c", Coach.class);
        return q.getResultList();
    }

    public Optional<Coach> findById(Long id) {
        return Optional.ofNullable(em.find(Coach.class, id));
    }

    public Coach save(Coach coach) {
        em.getTransaction().begin();
        try {
            if (coach.getId() == null) {
                em.persist(coach);
            } else {
                coach = em.merge(coach);
            }
            em.getTransaction().commit();
            return coach;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void delete(Coach coach) {
        em.getTransaction().begin();
        try {
            Coach c = em.find(Coach.class, coach.getId());
            if (c != null) em.remove(c);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
