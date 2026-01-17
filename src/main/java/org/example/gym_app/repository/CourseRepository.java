package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.Course;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CourseRepository {

    @Inject
    private EntityManager em;

    public List<Course> findAll() {
        TypedQuery<Course> q = em.createQuery("SELECT c FROM Course c LEFT JOIN FETCH c.coach", Course.class);
        return q.getResultList();
    }

    public Optional<Course> findById(Long id) {
        return Optional.ofNullable(em.find(Course.class, id));
    }

    public Course save(Course course) {
        em.getTransaction().begin();
        try {
            if (course.getId() == null) {
                em.persist(course);
            } else {
                course = em.merge(course);
            }
            em.getTransaction().commit();
            return course;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void delete(Course course) {
        em.getTransaction().begin();
        try {
            Course c = em.find(Course.class, course.getId());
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
