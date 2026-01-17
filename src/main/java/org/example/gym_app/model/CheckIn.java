package org.example.gym_app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité pour enregistrer les check-ins / présences des membres
 */
@Entity
@Table(name = "checkin")
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "checkin_time", nullable = false)
    private LocalDateTime checkinTime;

    @Column(name = "checkout_time")
    private LocalDateTime checkoutTime;

    @Column(name = "duration_minutes") // Calculé automatiquement si checkout
    private Integer durationMinutes;

    @Column(name = "location")
    private String location; // Optionnel : GPS ou zone salle

    @Column(name = "notes")
    private String notes; // Ex: "Séance jambes", "Cardio"

    @Column(name = "calories_burned")
    private Integer caloriesBurned; // Estimation

    // Getters/Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }

    public LocalDateTime getCheckinTime() { return checkinTime; }
    public void setCheckinTime(LocalDateTime checkinTime) { this.checkinTime = checkinTime; }

    public LocalDateTime getCheckoutTime() { return checkoutTime; }
    public void setCheckoutTime(LocalDateTime checkoutTime) {
        this.checkoutTime = checkoutTime;
        calculateDuration();
    }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Integer getCaloriesBurned() { return caloriesBurned; }
    public void setCaloriesBurned(Integer caloriesBurned) { this.caloriesBurned = caloriesBurned; }

    // Helper method
    private void calculateDuration() {
        if (checkinTime != null && checkoutTime != null) {
            long minutes = java.time.Duration.between(checkinTime, checkoutTime).toMinutes();
            this.durationMinutes = (int) minutes;
        }
    }
}

