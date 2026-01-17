package org.example.gym_app.repository;

import org.example.gym_app.model.Invoice;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class InvoiceRepository {

    @Inject
    private EntityManager em;

    public List<Invoice> findAll() { TypedQuery<Invoice> q = em.createQuery("SELECT i FROM Invoice i", Invoice.class); return q.getResultList(); }
    public Optional<Invoice> findById(Long id) { return Optional.ofNullable(em.find(Invoice.class, id)); }

    @Transactional
    public Invoice save(Invoice invoice) { if (invoice.getId() == null) { em.persist(invoice); return invoice; } return em.merge(invoice); }

    @Transactional
    public void delete(Invoice invoice) { Invoice p = em.find(Invoice.class, invoice.getId()); if (p != null) em.remove(p); }
}

