package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.gym_app.model.CheckIn;

import java.util.List;

@ApplicationScoped
public class CheckInRepository {

    @Inject
    private EntityManager em;

    public void save(CheckIn checkin) {
        em.persist(checkin);
    }

    public CheckIn findById(Long id) {
        return em.find(CheckIn.class, id);
    }

    public List<CheckIn> findByMemberId(Long memberId, int limit) {
        return em.createQuery(
            "SELECT c FROM CheckIn c WHERE c.member.id = :memberId ORDER BY c.checkinTime DESC",
            CheckIn.class)
            .setParameter("memberId", memberId)
            .setMaxResults(limit)
            .getResultList();
    }

    public Long countTodayCheckins() {
        return em.createQuery(
            "SELECT COUNT(c) FROM CheckIn c WHERE DATE(c.checkinTime) = CURRENT_DATE",
            Long.class)
            .getSingleResult();
    }

    public void update(CheckIn checkin) {
        em.merge(checkin);
    }

    public void delete(CheckIn checkin) {
        em.remove(em.merge(checkin));
    }
}

