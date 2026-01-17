package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.MemberProgram;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MemberProgramRepository {

    @Inject
    private EntityManager em;

    public List<MemberProgram> findAll() {
        TypedQuery<MemberProgram> q = em.createQuery("SELECT mp FROM MemberProgram mp LEFT JOIN FETCH mp.member LEFT JOIN FETCH mp.program", MemberProgram.class);
        return q.getResultList();
    }

    public Optional<MemberProgram> findById(Long id) {
        return Optional.ofNullable(em.find(MemberProgram.class, id));
    }

    public MemberProgram save(MemberProgram mp) {
        em.getTransaction().begin();
        try {
            if (mp.getId() == null) {
                em.persist(mp);
            } else {
                mp = em.merge(mp);
            }
            em.getTransaction().commit();
            return mp;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void delete(MemberProgram mp) {
        em.getTransaction().begin();
        try {
            MemberProgram e = em.find(MemberProgram.class, mp.getId());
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
