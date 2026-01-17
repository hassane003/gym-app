package org.example.gym_app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité pour le système de points et gamification
 */
@Entity
@Table(name = "member_points")
public class MemberPoints {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "member_id", unique = true, nullable = false)
    private Member member;

    @Column(name = "total_points", nullable = false)
    private Integer totalPoints = 0;

    @Column(name = "current_level")
    private String currentLevel = "BRONZE"; // BRONZE, SILVER, GOLD, PLATINUM

    @Column(name = "current_streak_days")
    private Integer currentStreakDays = 0;

    @Column(name = "best_streak_days")
    private Integer bestStreakDays = 0;

    @Column(name = "last_checkin_date")
    private LocalDateTime lastCheckinDate;

    @Column(name = "total_checkins")
    private Integer totalCheckins = 0;

    @Column(name = "total_workouts")
    private Integer totalWorkouts = 0;

    @Column(name = "total_courses_attended")
    private Integer totalCoursesAttended = 0;

    // Getters/Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }

    public Integer getTotalPoints() { return totalPoints; }
    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
        updateLevel();
    }

    public String getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(String currentLevel) { this.currentLevel = currentLevel; }

    public Integer getCurrentStreakDays() { return currentStreakDays; }
    public void setCurrentStreakDays(Integer currentStreakDays) {
        this.currentStreakDays = currentStreakDays;
        if (currentStreakDays > bestStreakDays) {
            this.bestStreakDays = currentStreakDays;
        }
    }

    public Integer getBestStreakDays() { return bestStreakDays; }
    public void setBestStreakDays(Integer bestStreakDays) { this.bestStreakDays = bestStreakDays; }

    public LocalDateTime getLastCheckinDate() { return lastCheckinDate; }
    public void setLastCheckinDate(LocalDateTime lastCheckinDate) { this.lastCheckinDate = lastCheckinDate; }

    public Integer getTotalCheckins() { return totalCheckins; }
    public void setTotalCheckins(Integer totalCheckins) { this.totalCheckins = totalCheckins; }

    public Integer getTotalWorkouts() { return totalWorkouts; }
    public void setTotalWorkouts(Integer totalWorkouts) { this.totalWorkouts = totalWorkouts; }

    public Integer getTotalCoursesAttended() { return totalCoursesAttended; }
    public void setTotalCoursesAttended(Integer totalCoursesAttended) { this.totalCoursesAttended = totalCoursesAttended; }

    // Helper methods
    public void addPoints(int points) {
        this.totalPoints += points;
        updateLevel();
    }

    private void updateLevel() {
        if (totalPoints >= 3001) {
            currentLevel = "PLATINUM";
        } else if (totalPoints >= 1501) {
            currentLevel = "GOLD";
        } else if (totalPoints >= 501) {
            currentLevel = "SILVER";
        } else {
            currentLevel = "BRONZE";
        }
    }

    public void incrementCheckin() {
        this.totalCheckins++;
    }

    public void incrementWorkout() {
        this.totalWorkouts++;
    }

    public void incrementCourseAttended() {
        this.totalCoursesAttended++;
    }
}

