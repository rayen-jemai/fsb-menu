package tn.fsb.nutri.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Personal daily nutrition targets for a user.
 */
public class NutritionGoal implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private double targetCalories = 2000.0;
    private double targetProteines = 120.0;
    private double targetGlucides = 250.0;
    private double targetLipides = 65.0;
    private Timestamp updatedAt;

    public NutritionGoal() {
    }

    public NutritionGoal(int userId) {
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getTargetCalories() {
        return targetCalories;
    }

    public void setTargetCalories(double targetCalories) {
        this.targetCalories = targetCalories;
    }

    public double getTargetProteines() {
        return targetProteines;
    }

    public void setTargetProteines(double targetProteines) {
        this.targetProteines = targetProteines;
    }

    public double getTargetGlucides() {
        return targetGlucides;
    }

    public void setTargetGlucides(double targetGlucides) {
        this.targetGlucides = targetGlucides;
    }

    public double getTargetLipides() {
        return targetLipides;
    }

    public void setTargetLipides(double targetLipides) {
        this.targetLipides = targetLipides;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
