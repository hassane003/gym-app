package org.example.gym_app.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entité pour suivre les mesures corporelles et la progression physique des membres
 */
@Entity
@Table(name = "body_measurement")
public class BodyMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "measurement_date", nullable = false)
    private LocalDate measurementDate;

    // Mesures corporelles
    @Column(name = "weight_kg")
    private Double weightKg;

    @Column(name = "height_cm")
    private Double heightCm;

    @Column(name = "bmi") // Calculé automatiquement
    private Double bmi;

    @Column(name = "body_fat_percentage")
    private Double bodyFatPercentage;

    @Column(name = "chest_cm")
    private Double chestCm;

    @Column(name = "waist_cm")
    private Double waistCm;

    @Column(name = "hips_cm")
    private Double hipsCm;

    @Column(name = "arm_cm")
    private Double armCm;

    @Column(name = "thigh_cm")
    private Double thighCm;

    @Column(name = "calf_cm")
    private Double calfCm;

    // Performance
    @Column(name = "bench_press_max_kg")
    private Double benchPressMaxKg;

    @Column(name = "squat_max_kg")
    private Double squatMaxKg;

    @Column(name = "deadlift_max_kg")
    private Double deadliftMaxKg;

    @Column(name = "run_5km_minutes")
    private Double run5kmMinutes;

    @Column(name = "vo2_max")
    private Double vo2Max;

    // Notes
    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "photo_front_path")
    private String photoFrontPath;

    @Column(name = "photo_side_path")
    private String photoSidePath;

    @Column(name = "photo_back_path")
    private String photoBackPath;

    // Getters/Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }

    public LocalDate getMeasurementDate() { return measurementDate; }
    public void setMeasurementDate(LocalDate measurementDate) { this.measurementDate = measurementDate; }

    public Double getWeightKg() { return weightKg; }
    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
        calculateBMI();
    }

    public Double getHeightCm() { return heightCm; }
    public void setHeightCm(Double heightCm) {
        this.heightCm = heightCm;
        calculateBMI();
    }

    public Double getBmi() { return bmi; }
    public void setBmi(Double bmi) { this.bmi = bmi; }

    public Double getBodyFatPercentage() { return bodyFatPercentage; }
    public void setBodyFatPercentage(Double bodyFatPercentage) { this.bodyFatPercentage = bodyFatPercentage; }

    public Double getChestCm() { return chestCm; }
    public void setChestCm(Double chestCm) { this.chestCm = chestCm; }

    public Double getWaistCm() { return waistCm; }
    public void setWaistCm(Double waistCm) { this.waistCm = waistCm; }

    public Double getHipsCm() { return hipsCm; }
    public void setHipsCm(Double hipsCm) { this.hipsCm = hipsCm; }

    public Double getArmCm() { return armCm; }
    public void setArmCm(Double armCm) { this.armCm = armCm; }

    public Double getThighCm() { return thighCm; }
    public void setThighCm(Double thighCm) { this.thighCm = thighCm; }

    public Double getCalfCm() { return calfCm; }
    public void setCalfCm(Double calfCm) { this.calfCm = calfCm; }

    public Double getBenchPressMaxKg() { return benchPressMaxKg; }
    public void setBenchPressMaxKg(Double benchPressMaxKg) { this.benchPressMaxKg = benchPressMaxKg; }

    public Double getSquatMaxKg() { return squatMaxKg; }
    public void setSquatMaxKg(Double squatMaxKg) { this.squatMaxKg = squatMaxKg; }

    public Double getDeadliftMaxKg() { return deadliftMaxKg; }
    public void setDeadliftMaxKg(Double deadliftMaxKg) { this.deadliftMaxKg = deadliftMaxKg; }

    public Double getRun5kmMinutes() { return run5kmMinutes; }
    public void setRun5kmMinutes(Double run5kmMinutes) { this.run5kmMinutes = run5kmMinutes; }

    public Double getVo2Max() { return vo2Max; }
    public void setVo2Max(Double vo2Max) { this.vo2Max = vo2Max; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getPhotoFrontPath() { return photoFrontPath; }
    public void setPhotoFrontPath(String photoFrontPath) { this.photoFrontPath = photoFrontPath; }

    public String getPhotoSidePath() { return photoSidePath; }
    public void setPhotoSidePath(String photoSidePath) { this.photoSidePath = photoSidePath; }

    public String getPhotoBackPath() { return photoBackPath; }
    public void setPhotoBackPath(String photoBackPath) { this.photoBackPath = photoBackPath; }

    // Helper method to calculate BMI
    private void calculateBMI() {
        if (weightKg != null && heightCm != null && heightCm > 0) {
            double heightM = heightCm / 100.0;
            this.bmi = weightKg / (heightM * heightM);
            this.bmi = Math.round(this.bmi * 10.0) / 10.0; // Round to 1 decimal
        }
    }
}

