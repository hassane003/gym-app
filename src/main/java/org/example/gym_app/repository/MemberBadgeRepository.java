package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.gym_app.model.MemberBadge;

import java.util.List;

@ApplicationScoped
public class MemberBadgeRepository {

    @Inject
    private EntityManager em;

    public void save(MemberBadge badge) {
        em.persist(badge);
    }

    public MemberBadge findById(Long id) {
        return em.find(MemberBadge.class, id);
    }

    public List<MemberBadge> findByMemberId(Long memberId) {
        return em.createQuery(
            "SELECT mb FROM MemberBadge mb WHERE mb.member.id = :memberId ORDER BY mb.unlockedAt DESC",
            MemberBadge.class)
            .setParameter("memberId", memberId)
            .getResultList();
    }

    public boolean hasBadge(Long memberId, String badgeCode) {
        Long count = em.createQuery(
            "SELECT COUNT(mb) FROM MemberBadge mb WHERE mb.member.id = :memberId AND mb.badgeCode = :code",
            Long.class)
            .setParameter("memberId", memberId)
            .setParameter("code", badgeCode)
            .getSingleResult();
        return count > 0;
    }
}

