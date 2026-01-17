package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.WaitlistEntry;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class WaitlistRepository {

    @Inject
    private EntityManager em;

    public List<WaitlistEntry> findAll() {
        TypedQuery<WaitlistEntry> q = em.createQuery("SELECT w FROM WaitlistEntry w LEFT JOIN FETCH w.course LEFT JOIN FETCH w.member ORDER BY w.createdAt", WaitlistEntry.class);
        return q.getResultList();
    }

    public List<WaitlistEntry> findByCourseId(Long courseId) {
        TypedQuery<WaitlistEntry> q = em.createQuery("SELECT w FROM WaitlistEntry w WHERE w.course.id = :cid ORDER BY w.createdAt", WaitlistEntry.class);
        q.setParameter("cid", courseId);
        return q.getResultList();
    }

    public Optional<WaitlistEntry> findById(Long id) {
        return Optional.ofNullable(em.find(WaitlistEntry.class, id));
    }

    public WaitlistEntry save(WaitlistEntry entry) {
        em.getTransaction().begin();
        try {
            if (entry.getId() == null) {
                em.persist(entry);
            } else {
                entry = em.merge(entry);
            }
            em.getTransaction().commit();
            return entry;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void delete(WaitlistEntry entry) {
        em.getTransaction().begin();
        try {
            WaitlistEntry e = em.find(WaitlistEntry.class, entry.getId());
            if (e != null) em.remove(e);
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw ex;
        }
    }
}
