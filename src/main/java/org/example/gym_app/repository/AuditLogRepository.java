package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.AuditLog;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class AuditLogRepository {

    @Inject
    private EntityManager em;

    public List<AuditLog> findAll() {
        TypedQuery<AuditLog> q = em.createQuery("SELECT a FROM AuditLog a ORDER BY a.timestamp DESC", AuditLog.class);
        return q.getResultList();
    }

    public List<AuditLog> findByUsername(String username) {
        TypedQuery<AuditLog> q = em.createQuery("SELECT a FROM AuditLog a WHERE a.username = :username ORDER BY a.timestamp DESC", AuditLog.class);
        q.setParameter("username", username);
        return q.getResultList();
    }

    public List<AuditLog> findByDateRange(LocalDateTime start, LocalDateTime end) {
        TypedQuery<AuditLog> q = em.createQuery("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :start AND :end ORDER BY a.timestamp DESC", AuditLog.class);
        q.setParameter("start", start);
        q.setParameter("end", end);
        return q.getResultList();
    }

    public void save(AuditLog auditLog) {
        em.getTransaction().begin();
        try {
            em.persist(auditLog);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}

