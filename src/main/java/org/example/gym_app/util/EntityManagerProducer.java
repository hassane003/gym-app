package org.example.gym_app.util;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * CDI Producer for EntityManager.
 * Required because @PersistenceContext doesn't work with Weld SE.
 */
@ApplicationScoped
public class EntityManagerProducer {

    private EntityManagerFactory emf;

    @PostConstruct
    public void init() {
        emf = Persistence.createEntityManagerFactory("gymPU");

        // Initialize database with seed data
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            boolean adminExists = em.createQuery("SELECT COUNT(u) FROM UserAccount u WHERE u.username = 'admin'", Long.class).getSingleResult() > 0;
            boolean coachExists = em.createQuery("SELECT COUNT(u) FROM UserAccount u WHERE u.username = 'coach1'", Long.class).getSingleResult() > 0;
            boolean memberExists = em.createQuery("SELECT COUNT(u) FROM UserAccount u WHERE u.username = 'member1'", Long.class).getSingleResult() > 0;

            if (!adminExists) {
                em.createNativeQuery("INSERT INTO user_account (username, password_hash, role, enabled, created_at) VALUES ('admin', 'admin123', 'ROLE_ADMIN', true, CURRENT_TIMESTAMP)").executeUpdate();
                em.createNativeQuery("INSERT INTO member (first_name, last_name, email, phone, join_date, status, user_account_id) VALUES ('Admin', 'User', 'admin@example.com', '', CURRENT_TIMESTAMP, 'ACTIVE', (SELECT id FROM user_account WHERE username='admin'))").executeUpdate();
            }
            if (!coachExists) {
                em.createNativeQuery("INSERT INTO user_account (username, password_hash, role, enabled, created_at) VALUES ('coach1', 'coach123', 'ROLE_COACH', true, CURRENT_TIMESTAMP)").executeUpdate();
                em.createNativeQuery("INSERT INTO member (first_name, last_name, email, phone, join_date, status, user_account_id) VALUES ('Coach', 'One', 'coach1@example.com', '', CURRENT_TIMESTAMP, 'ACTIVE', (SELECT id FROM user_account WHERE username='coach1'))").executeUpdate();
            }
            if (!memberExists) {
                em.createNativeQuery("INSERT INTO user_account (username, password_hash, role, enabled, created_at) VALUES ('member1', 'member123', 'ROLE_MEMBER', true, CURRENT_TIMESTAMP)").executeUpdate();
                em.createNativeQuery("INSERT INTO member (first_name, last_name, email, phone, join_date, status, user_account_id) VALUES ('Member', 'One', 'member1@example.com', '', CURRENT_TIMESTAMP, 'ACTIVE', (SELECT id FROM user_account WHERE username='member1'))").executeUpdate();
            }

            if (!adminExists || !coachExists || !memberExists) {
                System.out.println("=== Seed data ensured: admin/admin123, coach1/coach123, member1/member123 ===");
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("Error seeding database: " + e.getMessage());
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    @Produces
    @RequestScoped
    public EntityManager createEntityManager() {
        return emf.createEntityManager();
    }

    public void closeEntityManager(@Disposes EntityManager em) {
        if (em.isOpen()) {
            em.close();
        }
    }

    @PreDestroy
    public void cleanup() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}

