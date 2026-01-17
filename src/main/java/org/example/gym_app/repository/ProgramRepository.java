package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.Program;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProgramRepository {

    @Inject
    private EntityManager em;

    public List<Program> findAll() {
        TypedQuery<Program> q = em.createQuery("SELECT p FROM Program p", Program.class);
        return q.getResultList();
    }

    public Optional<Program> findById(Long id) {
        return Optional.ofNullable(em.find(Program.class, id));
    }

    public Program save(Program program) {
        em.getTransaction().begin();
        try {
            if (program.getId() == null) {
                em.persist(program);
            } else {
                program = em.merge(program);
            }
            em.getTransaction().commit();
            return program;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void delete(Program program) {
        em.getTransaction().begin();
        try {
            Program p = em.find(Program.class, program.getId());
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
