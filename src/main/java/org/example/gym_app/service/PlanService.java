package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.Plan;
import org.example.gym_app.repository.PlanRepository;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PlanService {

    @Inject
    PlanRepository planRepository;

    public List<Plan> listAll() {
        return planRepository.findAll();
    }

    public Optional<Plan> findById(Long id) {
        return planRepository.findById(id);
    }

    public Plan create(Plan plan) {
        return planRepository.save(plan);
    }

    public Plan update(Long id, Plan update) {
        Optional<Plan> existing = planRepository.findById(id);
        if (existing.isEmpty()) return null;
        Plan p = existing.get();
        p.setName(update.getName());
        p.setPrice(update.getPrice());
        p.setDurationDays(update.getDurationDays());
        p.setAccessFeatures(update.getAccessFeatures());
        return planRepository.save(p);
    }

    public boolean delete(Long id) {
        Optional<Plan> existing = planRepository.findById(id);
        if (existing.isEmpty()) return false;
        planRepository.delete(existing.get());
        return true;
    }
}

