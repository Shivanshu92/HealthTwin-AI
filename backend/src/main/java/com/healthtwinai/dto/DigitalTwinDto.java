package com.healthtwinai.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class DigitalTwinDto {
    private String id;
    private String patientId;
    @Min(value = 1, message = "Age must be at least 1")
    @Max(value = 120, message = "Age must be at most 120")
    private Integer age;
    private String gender;
    @DecimalMin(value = "50.0", message = "Height must be at least 50 cm")
    @DecimalMax(value = "260.0", message = "Height must be at most 260 cm")
    private Double height;
    @DecimalMin(value = "10.0", message = "Weight must be at least 10 kg")
    @DecimalMax(value = "300.0", message = "Weight must be at most 300 kg")
    private Double weight;
    private Double bmi;
    private String bmiCategory;

    // Physiological state
    private Integer systolicBp;
    private Integer diastolicBp;
    private Integer heartRate;
    private Double bloodGlucose;
    private Double oxygenSaturation;
    private Double bodyTemperature;
    private List<String> currentSymptoms = new ArrayList<>();

    // Medical & Lifestyle Context
    private List<String> existingConditions = new ArrayList<>();
    private Map<String, String> lifestyleInfo = new HashMap<>();
    private Map<String, Double> labParameters = new HashMap<>();

    // Status summary
    private String healthStatus;
    private Integer activeAlertCount;
    private Integer totalObservationsCount;
    private String latestObservationId;
    private Instant latestObservationTime;

    // Predictions
    private Double lastDiabetesRiskScore;
    private String lastDiabetesRiskLevel;
    private Double lastHeartRiskScore;
    private String lastHeartRiskLevel;

    private Instant lastUpdated;

    public DigitalTwinDto() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Double getBmi() { return bmi; }
    public void setBmi(Double bmi) { this.bmi = bmi; }

    public String getBmiCategory() { return bmiCategory; }
    public void setBmiCategory(String bmiCategory) { this.bmiCategory = bmiCategory; }

    public Integer getSystolicBp() { return systolicBp; }
    public void setSystolicBp(Integer systolicBp) { this.systolicBp = systolicBp; }

    public Integer getDiastolicBp() { return diastolicBp; }
    public void setDiastolicBp(Integer diastolicBp) { this.diastolicBp = diastolicBp; }

    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }

    public Double getBloodGlucose() { return bloodGlucose; }
    public void setBloodGlucose(Double bloodGlucose) { this.bloodGlucose = bloodGlucose; }

    public Double getOxygenSaturation() { return oxygenSaturation; }
    public void setOxygenSaturation(Double oxygenSaturation) { this.oxygenSaturation = oxygenSaturation; }

    public Double getBodyTemperature() { return bodyTemperature; }
    public void setBodyTemperature(Double bodyTemperature) { this.bodyTemperature = bodyTemperature; }

    public List<String> getCurrentSymptoms() { return currentSymptoms; }
    public void setCurrentSymptoms(List<String> currentSymptoms) { this.currentSymptoms = currentSymptoms; }

    public List<String> getExistingConditions() { return existingConditions; }
    public void setExistingConditions(List<String> existingConditions) { this.existingConditions = existingConditions; }

    public Map<String, String> getLifestyleInfo() { return lifestyleInfo; }
    public void setLifestyleInfo(Map<String, String> lifestyleInfo) { this.lifestyleInfo = lifestyleInfo; }

    public Map<String, Double> getLabParameters() { return labParameters; }
    public void setLabParameters(Map<String, Double> labParameters) { this.labParameters = labParameters; }

    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }

    public Integer getActiveAlertCount() { return activeAlertCount; }
    public void setActiveAlertCount(Integer activeAlertCount) { this.activeAlertCount = activeAlertCount; }

    public Integer getTotalObservationsCount() { return totalObservationsCount; }
    public void setTotalObservationsCount(Integer totalObservationsCount) { this.totalObservationsCount = totalObservationsCount; }

    public String getLatestObservationId() { return latestObservationId; }
    public void setLatestObservationId(String latestObservationId) { this.latestObservationId = latestObservationId; }

    public Instant getLatestObservationTime() { return latestObservationTime; }
    public void setLatestObservationTime(Instant latestObservationTime) { this.latestObservationTime = latestObservationTime; }

    public Double getLastDiabetesRiskScore() { return lastDiabetesRiskScore; }
    public void setLastDiabetesRiskScore(Double lastDiabetesRiskScore) { this.lastDiabetesRiskScore = lastDiabetesRiskScore; }

    public String getLastDiabetesRiskLevel() { return lastDiabetesRiskLevel; }
    public void setLastDiabetesRiskLevel(String lastDiabetesRiskLevel) { this.lastDiabetesRiskLevel = lastDiabetesRiskLevel; }

    public Double getLastHeartRiskScore() { return lastHeartRiskScore; }
    public void setLastHeartRiskScore(Double lastHeartRiskScore) { this.lastHeartRiskScore = lastHeartRiskScore; }

    public String getLastHeartRiskLevel() { return lastHeartRiskLevel; }
    public void setLastHeartRiskLevel(String lastHeartRiskLevel) { this.lastHeartRiskLevel = lastHeartRiskLevel; }

    public Instant getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}
