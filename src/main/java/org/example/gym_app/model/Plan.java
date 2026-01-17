package org.example.gym_app.model;

import jakarta.persistence.*;

@Entity
@Table(name = "plan")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name; // Mensuel / Trimestriel / Annuel

    @Column(name = "duration_days")
    private int durationDays; // durée en jours

    @Column(name = "price")
    private double price;

    @Column(name = "access_features")
    private String accessFeatures; // muscu, cardio, cours (CSV)

    // getters/setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(int durationDays) {
        this.durationDays = durationDays;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getAccessFeatures() {
        return accessFeatures;
    }

    public void setAccessFeatures(String accessFeatures) {
        this.accessFeatures = accessFeatures;
    }
}

