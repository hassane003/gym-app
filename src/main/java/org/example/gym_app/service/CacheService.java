package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.gym_app.model.Coach;
import org.example.gym_app.model.Plan;
import org.example.gym_app.repository.CoachRepository;
import org.example.gym_app.repository.PlanRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service de cache en mémoire pour les données rarement modifiées
 * Améliore les performances en évitant des requêtes DB répétées
 */
@ApplicationScoped
public class CacheService {

    @Inject
    PlanRepository planRepository;

    @Inject
    CoachRepository coachRepository;

    // Cache des plans
    private List<Plan> plansCache;
    private LocalDateTime lastPlansCacheUpdate;
    private static final int CACHE_DURATION_MINUTES = 5;

    // Cache des coachs
    private List<Coach> coachesCache;
    private LocalDateTime lastCoachesCacheUpdate;

    /**
     * Récupère les plans depuis le cache ou la DB si expiré
     */
    public List<Plan> getCachedPlans() {
        if (shouldRefreshPlansCache()) {
            refreshPlansCache();
        }
        return plansCache;
    }

    /**
     * Récupère les coachs depuis le cache ou la DB si expiré
     */
    public List<Coach> getCachedCoaches() {
        if (shouldRefreshCoachesCache()) {
            refreshCoachesCache();
        }
        return coachesCache;
    }

    /**
     * Force le rafraîchissement du cache des plans
     */
    public void refreshPlansCache() {
        plansCache = planRepository.findAll();
        lastPlansCacheUpdate = LocalDateTime.now();
        System.out.println("[CACHE] Plans cache refreshed - " + plansCache.size() + " items");
    }

    /**
     * Force le rafraîchissement du cache des coachs
     */
    public void refreshCoachesCache() {
        coachesCache = coachRepository.findAll();
        lastCoachesCacheUpdate = LocalDateTime.now();
        System.out.println("[CACHE] Coaches cache refreshed - " + coachesCache.size() + " items");
    }

    /**
     * Invalide le cache des plans (appeler après modification)
     */
    public void invalidatePlansCache() {
        plansCache = null;
        lastPlansCacheUpdate = null;
        System.out.println("[CACHE] Plans cache invalidated");
    }

    /**
     * Invalide le cache des coachs (appeler après modification)
     */
    public void invalidateCoachesCache() {
        coachesCache = null;
        lastCoachesCacheUpdate = null;
        System.out.println("[CACHE] Coaches cache invalidated");
    }

    /**
     * Invalide tous les caches
     */
    public void invalidateAll() {
        invalidatePlansCache();
        invalidateCoachesCache();
        System.out.println("[CACHE] All caches invalidated");
    }

    // Helpers privés

    private boolean shouldRefreshPlansCache() {
        return plansCache == null
            || lastPlansCacheUpdate == null
            || lastPlansCacheUpdate.isBefore(LocalDateTime.now().minusMinutes(CACHE_DURATION_MINUTES));
    }

    private boolean shouldRefreshCoachesCache() {
        return coachesCache == null
            || lastCoachesCacheUpdate == null
            || lastCoachesCacheUpdate.isBefore(LocalDateTime.now().minusMinutes(CACHE_DURATION_MINUTES));
    }
}

