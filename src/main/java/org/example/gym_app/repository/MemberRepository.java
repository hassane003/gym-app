package org.example.gym_app.repository;

import org.example.gym_app.model.Member;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MemberRepository {

    @Inject
    private EntityManager em;

    public List<Member> findAll() {
        TypedQuery<Member> q = em.createQuery("SELECT m FROM Member m", Member.class);
        return q.getResultList();
    }

    public Optional<Member> findById(Long id) {
        return Optional.ofNullable(em.find(Member.class, id));
    }

    public Optional<Member> findByEmail(String email) {
        TypedQuery<Member> q = em.createQuery("SELECT m FROM Member m WHERE m.email = :email", Member.class);
        q.setParameter("email", email);
        List<Member> res = q.getResultList();
        if (res.isEmpty()) return Optional.empty();
        return Optional.of(res.get(0));
    }

    public Member save(Member member) {
        em.getTransaction().begin();
        try {
            if (member.getId() == null) {
                em.persist(member);
            } else {
                member = em.merge(member);
            }
            em.getTransaction().commit();
            return member;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    public void delete(Member member) {
        em.getTransaction().begin();
        try {
            Member m = em.find(Member.class, member.getId());
            if (m != null) em.remove(m);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
