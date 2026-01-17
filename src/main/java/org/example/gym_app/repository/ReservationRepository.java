package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.gym_app.model.Reservation;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ReservationRepository {

    @Inject
    private EntityManager em;

    public List<Reservation> findAll() {
        TypedQuery<Reservation> q = em.createQuery("SELECT r FROM Reservation r LEFT JOIN FETCH r.course c LEFT JOIN FETCH c.coach LEFT JOIN FETCH r.member", Reservation.class);
        return q.getResultList();
    }

    public Optional<Reservation> findById(Long id) {
        return Optional.ofNullable(em.find(Reservation.class, id));
    }

    public Reservation save(Reservation reservation) {
        em.getTransaction().begin();
        try {
            if (reservation.getId() == null) {
                em.persist(reservation);
            } else {
                reservation = em.merge(reservation);
            }
            em.getTransaction().commit();
            return reservation;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void delete(Reservation reservation) {
        em.getTransaction().begin();
        try {
            Reservation r = em.find(Reservation.class, reservation.getId());
            if (r != null) em.remove(r);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
