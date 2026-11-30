package com.healthtwinai.dto;

import com.healthtwinai.entity.AlertStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AlertReviewRequestDto {

    @NotNull(message = "Review status is required")
    private AlertStatus status = AlertStatus.REVIEWED;

    @Size(max = 4000, message = "Doctor notes must be at most 4000 characters")
    private String doctorNotes;

    public AlertReviewRequestDto() {}

    public AlertStatus getStatus() { return status; }
    public void setStatus(AlertStatus status) { this.status = status; }

    public String getDoctorNotes() { return doctorNotes; }
    public void setDoctorNotes(String doctorNotes) { this.doctorNotes = doctorNotes; }
}
