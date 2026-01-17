package org.example.gym_app.repository;

import org.example.gym_app.model.ClassSession;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ClassSessionRepository {

    @Inject
    private EntityManager em;

    public List<ClassSession> findAll() { TypedQuery<ClassSession> q = em.createQuery("SELECT c FROM ClassSession c", ClassSession.class); return q.getResultList(); }
    public Optional<ClassSession> findById(Long id) { return Optional.ofNullable(em.find(ClassSession.class, id)); }

    @Transactional
    public ClassSession save(ClassSession cs) { if (cs.getId() == null) { em.persist(cs); return cs; } return em.merge(cs); }

    @Transactional
    public void delete(ClassSession cs) { ClassSession p = em.find(ClassSession.class, cs.getId()); if (p != null) em.remove(p); }
}

