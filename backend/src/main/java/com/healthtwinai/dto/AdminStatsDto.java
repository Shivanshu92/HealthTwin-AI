package com.healthtwinai.dto;

import java.util.HashMap;
import java.util.Map;

public class AdminStatsDto {
    private long totalUsers;
    private long totalPatients;
    private long totalDoctors;
    private long totalDigitalTwins;
    private long totalObservations;
    private long totalPredictions;
    private long totalAlerts;
    private long pendingAlerts;
    private Map<String, Long> userCountByRole = new HashMap<>();

    public AdminStatsDto() {}

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getTotalPatients() { return totalPatients; }
    public void setTotalPatients(long totalPatients) { this.totalPatients = totalPatients; }

    public long getTotalDoctors() { return totalDoctors; }
    public void setTotalDoctors(long totalDoctors) { this.totalDoctors = totalDoctors; }

    public long getTotalDigitalTwins() { return totalDigitalTwins; }
    public void setTotalDigitalTwins(long totalDigitalTwins) { this.totalDigitalTwins = totalDigitalTwins; }

    public long getTotalObservations() { return totalObservations; }
    public void setTotalObservations(long totalObservations) { this.totalObservations = totalObservations; }

    public long getTotalPredictions() { return totalPredictions; }
    public void setTotalPredictions(long totalPredictions) { this.totalPredictions = totalPredictions; }

    public long getTotalAlerts() { return totalAlerts; }
    public void setTotalAlerts(long totalAlerts) { this.totalAlerts = totalAlerts; }

    public long getPendingAlerts() { return pendingAlerts; }
    public void setPendingAlerts(long pendingAlerts) { this.pendingAlerts = pendingAlerts; }

    public Map<String, Long> getUserCountByRole() { return userCountByRole; }
    public void setUserCountByRole(Map<String, Long> userCountByRole) { this.userCountByRole = userCountByRole; }
}
