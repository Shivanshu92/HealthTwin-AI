package com.healthtwinai.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "digital_twins")
public class DigitalTwin {

    @Id
    private String id;

    @Indexed(unique = true)
    private String patientId;

    private Integer age;
    private String gender;
    private Double height; // in cm
    private Double weight; // in kg
    private Double bmi;
    private String bmiCategory;

    // Latest Physiological State
    private Integer systolicBp;
    private Integer diastolicBp;
    private Integer heartRate;
    private Double bloodGlucose;
    private Double oxygenSaturation;
    private Double bodyTemperature;
    private List<String> currentSymptoms = new ArrayList<>();

    // Medical Context & Lifestyle State
    private List<String> existingConditions = new ArrayList<>();
    private Map<String, String> lifestyleInfo = new HashMap<>();
    private Map<String, Double> labParameters = new HashMap<>();

    // Status Summary
    private String healthStatus = "NO_DATA"; // NO_DATA, NORMAL, ATTENTION_REQUIRED, CRITICAL
    private Integer activeAlertCount = 0;
    private Integer totalObservationsCount = 0;
    private String latestObservationId;
    private Instant latestObservationTime;

    // Latest Model Predictions
    private Double lastDiabetesRiskScore;
    private String lastDiabetesRiskLevel;
    private Double lastHeartRiskScore;
    private String lastHeartRiskLevel;

    private Instant createdAt = Instant.now();
    private Instant lastUpdated = Instant.now();

    public DigitalTwin() {}

    public DigitalTwin(String patientId) {
        this.patientId = patientId;
        this.createdAt = Instant.now();
        this.lastUpdated = Instant.now();
    }

    public void updateBmi() {
        if (this.height != null && this.weight != null && this.height > 50 && this.weight > 10) {
            double heightM = this.height / 100.0;
            this.bmi = Math.round((this.weight / (heightM * heightM)) * 10.0) / 10.0;
            if (this.bmi < 18.5) {
                this.bmiCategory = "UNDERWEIGHT";
            } else if (this.bmi < 25.0) {
                this.bmiCategory = "NORMAL";
            } else if (this.bmi < 30.0) {
                this.bmiCategory = "OVERWEIGHT";
            } else {
                this.bmiCategory = "OBESE";
            }
        }
    }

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

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}
