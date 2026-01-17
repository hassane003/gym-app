package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.example.gym_app.model.UserAccount;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UserAccountRepository {

    @Inject
    private EntityManager em;

    public Optional<UserAccount> findById(Long id) {
        return Optional.ofNullable(em.find(UserAccount.class, id));
    }

    public Optional<UserAccount> findByUsername(String username) {
        TypedQuery<UserAccount> q = em.createQuery("SELECT u FROM UserAccount u WHERE u.username = :username", UserAccount.class);
        q.setParameter("username", username);
        List<UserAccount> res = q.getResultList();
        if (res.isEmpty()) return Optional.empty();
        return Optional.of(res.get(0));
    }

    @Transactional
    public UserAccount save(UserAccount user) {
        em.getTransaction().begin();
        try {
            if (user.getId() == null) {
                em.persist(user);
            } else {
                user = em.merge(user);
            }
            em.getTransaction().commit();
            return user;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
