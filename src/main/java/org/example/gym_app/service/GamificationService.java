package org.example.gym_app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.example.gym_app.model.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service de gamification pour gérer points, badges et streaks
 */
@ApplicationScoped
public class GamificationService {

    @Inject
    private EntityManager em;

    // Points configuration
    private static final int POINTS_CHECKIN = 10;
    private static final int POINTS_WORKOUT = 20;
    private static final int POINTS_COURSE = 15;
    private static final int POINTS_STREAK_7DAYS = 100;
    private static final int POINTS_STREAK_30DAYS = 500;

    /**
     * Récupère ou crée le profil points d'un membre
     */
    @Transactional
    public MemberPoints getOrCreateMemberPoints(Member member) {
        List<MemberPoints> existing = em.createQuery(
            "SELECT mp FROM MemberPoints mp WHERE mp.member.id = :memberId",
            MemberPoints.class)
            .setParameter("memberId", member.getId())
            .getResultList();

        if (existing.isEmpty()) {
            MemberPoints mp = new MemberPoints();
            mp.setMember(member);
            mp.setTotalPoints(0);
            mp.setCurrentLevel("BRONZE");
            mp.setCurrentStreakDays(0);
            mp.setBestStreakDays(0);
            mp.setTotalCheckins(0);
            mp.setTotalWorkouts(0);
            mp.setTotalCoursesAttended(0);
            em.persist(mp);
            return mp;
        }

        return existing.get(0);
    }

    /**
     * Enregistre un check-in et attribue des points
     */
    @Transactional
    public void recordCheckin(Member member) {
        MemberPoints mp = getOrCreateMemberPoints(member);

        // Ajouter points check-in
        mp.addPoints(POINTS_CHECKIN);
        mp.incrementCheckin();

        // Gérer le streak
        updateStreak(mp);

        mp.setLastCheckinDate(LocalDateTime.now());
        em.merge(mp);

        System.out.println(String.format("[GAMIFICATION] Check-in recorded for %s - %d points awarded",
            member.getFirstName(), POINTS_CHECKIN));
    }

    /**
     * Enregistre une séance complétée
     */
    @Transactional
    public void recordWorkoutCompleted(Member member) {
        MemberPoints mp = getOrCreateMemberPoints(member);
        mp.addPoints(POINTS_WORKOUT);
        mp.incrementWorkout();
        em.merge(mp);

        System.out.println(String.format("[GAMIFICATION] Workout completed for %s - %d points awarded",
            member.getFirstName(), POINTS_WORKOUT));
    }

    /**
     * Enregistre la participation à un cours
     */
    @Transactional
    public void recordCourseAttended(Member member) {
        MemberPoints mp = getOrCreateMemberPoints(member);
        mp.addPoints(POINTS_COURSE);
        mp.incrementCourseAttended();
        em.merge(mp);

        System.out.println(String.format("[GAMIFICATION] Course attended for %s - %d points awarded",
            member.getFirstName(), POINTS_COURSE));
    }

    /**
     * Met à jour le streak (jours consécutifs)
     */
    private void updateStreak(MemberPoints mp) {
        LocalDateTime last = mp.getLastCheckinDate();
        LocalDateTime now = LocalDateTime.now();

        if (last == null) {
            // Premier check-in
            mp.setCurrentStreakDays(1);
        } else {
            long daysBetween = ChronoUnit.DAYS.between(last.toLocalDate(), now.toLocalDate());

            if (daysBetween == 1) {
                // Check-in jour suivant -> continuer le streak
                mp.setCurrentStreakDays(mp.getCurrentStreakDays() + 1);

                // Bonus streak 7 jours
                if (mp.getCurrentStreakDays() % 7 == 0) {
                    mp.addPoints(POINTS_STREAK_7DAYS);
                    System.out.println(String.format("[GAMIFICATION] Streak bonus! %d days - %d points",
                        mp.getCurrentStreakDays(), POINTS_STREAK_7DAYS));
                }

                // Bonus streak 30 jours
                if (mp.getCurrentStreakDays() == 30) {
                    mp.addPoints(POINTS_STREAK_30DAYS);
                    awardBadge(mp.getMember(), "STREAK_MASTER", "Streak Master",
                        "30 jours consécutifs!", "🔥", POINTS_STREAK_30DAYS);
                }
            } else if (daysBetween > 1) {
                // Streak cassé
                mp.setCurrentStreakDays(1);
            }
            // Si daysBetween == 0 (même jour), ne rien faire
        }
    }

    /**
     * Attribue un badge à un membre
     */
    @Transactional
    public void awardBadge(Member member, String badgeCode, String badgeName,
                           String description, String icon, int points) {
        // Vérifier si badge déjà attribué
        List<MemberBadge> existing = em.createQuery(
            "SELECT mb FROM MemberBadge mb WHERE mb.member.id = :memberId AND mb.badgeCode = :code",
            MemberBadge.class)
            .setParameter("memberId", member.getId())
            .setParameter("code", badgeCode)
            .getResultList();

        if (existing.isEmpty()) {
            MemberBadge badge = new MemberBadge();
            badge.setMember(member);
            badge.setBadgeCode(badgeCode);
            badge.setBadgeName(badgeName);
            badge.setBadgeDescription(description);
            badge.setBadgeIcon(icon);
            badge.setUnlockedAt(LocalDateTime.now());
            badge.setPointsAwarded(points);
            em.persist(badge);

            System.out.println(String.format("[GAMIFICATION] Badge '%s' awarded to %s!",
                badgeName, member.getFirstName()));
        }
    }

    /**
     * Vérifie et attribue les badges basés sur les statistiques
     */
    @Transactional
    public void checkAndAwardBadges(Member member) {
        MemberPoints mp = getOrCreateMemberPoints(member);

        // Badge: 50 check-ins
        if (mp.getTotalCheckins() >= 50) {
            awardBadge(member, "REGULAR_50", "Habitué", "50 présences", "⭐", 100);
        }

        // Badge: 100 check-ins
        if (mp.getTotalCheckins() >= 100) {
            awardBadge(member, "REGULAR_100", "Fidèle", "100 présences", "💎", 200);
        }

        // Badge: 20 workouts
        if (mp.getTotalWorkouts() >= 20) {
            awardBadge(member, "DEDICATED_20", "Assidu", "20 séances complétées", "💪", 100);
        }

        // Badge: 50 cours
        if (mp.getTotalCoursesAttended() >= 50) {
            awardBadge(member, "CLASS_LOVER", "Fan de Cours", "50 cours collectifs", "📚", 150);
        }

        // Badge: Level GOLD
        if ("GOLD".equals(mp.getCurrentLevel())) {
            awardBadge(member, "LEVEL_GOLD", "Membre Or", "Atteindre niveau Gold", "🥇", 0);
        }

        // Badge: Level PLATINUM
        if ("PLATINUM".equals(mp.getCurrentLevel())) {
            awardBadge(member, "LEVEL_PLATINUM", "Membre Platine", "Atteindre niveau Platine", "💎", 0);
        }
    }

    /**
     * Récupère les badges d'un membre
     */
    public List<MemberBadge> getMemberBadges(Member member) {
        return em.createQuery(
            "SELECT mb FROM MemberBadge mb WHERE mb.member.id = :memberId ORDER BY mb.unlockedAt DESC",
            MemberBadge.class)
            .setParameter("memberId", member.getId())
            .getResultList();
    }

    /**
     * Récupère le leaderboard (top 10)
     */
    public List<MemberPoints> getLeaderboard(int limit) {
        return em.createQuery(
            "SELECT mp FROM MemberPoints mp ORDER BY mp.totalPoints DESC",
            MemberPoints.class)
            .setMaxResults(limit)
            .getResultList();
    }
}

