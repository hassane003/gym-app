package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.gym_app.model.MemberPoints;

import java.util.List;

@ApplicationScoped
public class MemberPointsRepository {

    @Inject
    private EntityManager em;

    public void save(MemberPoints points) {
        em.persist(points);
    }

    public MemberPoints findById(Long id) {
        return em.find(MemberPoints.class, id);
    }

    public MemberPoints findByMemberId(Long memberId) {
        List<MemberPoints> results = em.createQuery(
            "SELECT mp FROM MemberPoints mp WHERE mp.member.id = :memberId",
            MemberPoints.class)
            .setParameter("memberId", memberId)
            .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public List<MemberPoints> findLeaderboard(int limit) {
        return em.createQuery(
            "SELECT mp FROM MemberPoints mp ORDER BY mp.totalPoints DESC",
            MemberPoints.class)
            .setMaxResults(limit)
            .getResultList();
    }

    public void update(MemberPoints points) {
        em.merge(points);
    }
}

