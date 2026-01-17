package org.example.gym_app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.gym_app.model.BodyMeasurement;

import java.util.List;

@ApplicationScoped
public class BodyMeasurementRepository {

    @Inject
    private EntityManager em;

    public void save(BodyMeasurement measurement) {
        em.persist(measurement);
    }

    public BodyMeasurement findById(Long id) {
        return em.find(BodyMeasurement.class, id);
    }

    public List<BodyMeasurement> findByMemberId(Long memberId) {
        return em.createQuery(
            "SELECT bm FROM BodyMeasurement bm WHERE bm.member.id = :memberId ORDER BY bm.measurementDate DESC",
            BodyMeasurement.class)
            .setParameter("memberId", memberId)
            .getResultList();
    }

    public BodyMeasurement findLatestByMemberId(Long memberId) {
        List<BodyMeasurement> results = em.createQuery(
            "SELECT bm FROM BodyMeasurement bm WHERE bm.member.id = :memberId ORDER BY bm.measurementDate DESC",
            BodyMeasurement.class)
            .setParameter("memberId", memberId)
            .setMaxResults(1)
            .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public void delete(BodyMeasurement measurement) {
        em.remove(em.merge(measurement));
    }
}

