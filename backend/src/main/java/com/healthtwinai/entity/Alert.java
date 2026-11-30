package com.healthtwinai.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "alerts")
public class Alert {

    @Id
    private String id;

    @Indexed
    private String patientId;

    private String observationId;
    private AlertSeverity severity;
    private AlertCategory category;
    private String parameterName;
    private String observedValue;
    private String thresholdRule;
    private String message;
    private AlertStatus status = AlertStatus.PENDING;
    private String reviewedByDoctorId;
    private String doctorNotes;
    private Instant reviewedAt;
    private Instant createdAt = Instant.now();

    public Alert() {}

    public Alert(String patientId, String observationId, AlertSeverity severity, AlertCategory category,
                 String parameterName, String observedValue, String thresholdRule, String message) {
        this.patientId = patientId;
        this.observationId = observationId;
        this.severity = severity;
        this.category = category;
        this.parameterName = parameterName;
        this.observedValue = observedValue;
        this.thresholdRule = thresholdRule;
        this.message = message;
        this.status = AlertStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getObservationId() { return observationId; }
    public void setObservationId(String observationId) { this.observationId = observationId; }

    public AlertSeverity getSeverity() { return severity; }
    public void setSeverity(AlertSeverity severity) { this.severity = severity; }

    public AlertCategory getCategory() { return category; }
    public void setCategory(AlertCategory category) { this.category = category; }

    public String getParameterName() { return parameterName; }
    public void setParameterName(String parameterName) { this.parameterName = parameterName; }

    public String getObservedValue() { return observedValue; }
    public void setObservedValue(String observedValue) { this.observedValue = observedValue; }

    public String getThresholdRule() { return thresholdRule; }
    public void setThresholdRule(String thresholdRule) { this.thresholdRule = thresholdRule; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public AlertStatus getStatus() { return status; }
    public void setStatus(AlertStatus status) { this.status = status; }

    public String getReviewedByDoctorId() { return reviewedByDoctorId; }
    public void setReviewedByDoctorId(String reviewedByDoctorId) { this.reviewedByDoctorId = reviewedByDoctorId; }

    public String getDoctorNotes() { return doctorNotes; }
    public void setDoctorNotes(String doctorNotes) { this.doctorNotes = doctorNotes; }

    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant reviewedAt) { this.reviewedAt = reviewedAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
