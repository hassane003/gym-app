package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.Plan;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PlanRepository {

    @Inject
    private EntityManager em;

    public List<Plan> findAll() {
        TypedQuery<Plan> q = em.createQuery("SELECT p FROM Plan p", Plan.class);
        return q.getResultList();
    }

    public Optional<Plan> findById(Long id) {
        return Optional.ofNullable(em.find(Plan.class, id));
    }

    public Plan save(Plan plan) {
        em.getTransaction().begin();
        try {
            if (plan.getId() == null) {
                em.persist(plan);
            } else {
                plan = em.merge(plan);
            }
            em.getTransaction().commit();
            return plan;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void delete(Plan plan) {
        em.getTransaction().begin();
        try {
            Plan p = em.find(Plan.class, plan.getId());
            if (p != null) em.remove(p);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
