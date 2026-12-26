package tn.fsb.nutri.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

/**
 * Daily nutritional intake snapshot for historical tracking.
 */
public class DailyLog implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private Date logDate;
    private double totalCalories;
    private double totalGlucides;
    private double totalProteines;
    private double totalLipides;
    private String notes;
    private Timestamp createdAt;

    public DailyLog() {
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

    public Date getLogDate() {
        return logDate;
    }

    public void setLogDate(Date logDate) {
        this.logDate = logDate;
    }

    public double getTotalCalories() {
        return totalCalories;
    }

    public void setTotalCalories(double totalCalories) {
        this.totalCalories = totalCalories;
    }

    public double getTotalGlucides() {
        return totalGlucides;
    }

    public void setTotalGlucides(double totalGlucides) {
        this.totalGlucides = totalGlucides;
    }

    public double getTotalProteines() {
        return totalProteines;
    }

    public void setTotalProteines(double totalProteines) {
        this.totalProteines = totalProteines;
    }

    public double getTotalLipides() {
        return totalLipides;
    }

    public void setTotalLipides(double totalLipides) {
        this.totalLipides = totalLipides;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
