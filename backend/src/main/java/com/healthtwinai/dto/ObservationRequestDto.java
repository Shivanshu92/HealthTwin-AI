package com.healthtwinai.dto;

import com.healthtwinai.entity.ObservationSource;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ObservationRequestDto {

    private String patientId;
    private Instant recordedAt;
    private ObservationSource source = ObservationSource.MANUAL;

    @Min(value = 40, message = "Systolic BP must be at least 40")
    @Max(value = 260, message = "Systolic BP must be at most 260")
    private Integer systolicBp;

    @Min(value = 30, message = "Diastolic BP must be at least 30")
    @Max(value = 180, message = "Diastolic BP must be at most 180")
    private Integer diastolicBp;

    @Min(value = 30, message = "Heart rate must be at least 30 bpm")
    @Max(value = 240, message = "Heart rate must be at most 240 bpm")
    private Integer heartRate;

    @Min(value = 20, message = "Blood glucose must be at least 20 mg/dL")
    @Max(value = 600, message = "Blood glucose must be at most 600 mg/dL")
    private Double bloodGlucose;

    @Min(value = 50, message = "SpO2 must be at least 50%")
    @Max(value = 100, message = "SpO2 must be at most 100%")
    private Double oxygenSaturation;

    @Min(value = 30, message = "Temperature must be at least 30°C")
    @Max(value = 45, message = "Temperature must be at most 45°C")
    private Double bodyTemperature;

    @Min(value = 10, message = "Weight must be at least 10 kg")
    @Max(value = 300, message = "Weight must be at most 300 kg")
    private Double weight;

    @Min(value = 50, message = "Height must be at least 50 cm")
    @Max(value = 260, message = "Height must be at most 260 cm")
    private Double height;

    private List<String> symptoms = new ArrayList<>();
    private String notes;

    public ObservationRequestDto() {}

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }

    public ObservationSource getSource() { return source; }
    public void setSource(ObservationSource source) { this.source = source; }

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

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }

    public List<String> getSymptoms() { return symptoms; }
    public void setSymptoms(List<String> symptoms) { this.symptoms = symptoms; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
