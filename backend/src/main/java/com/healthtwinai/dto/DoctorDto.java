package com.healthtwinai.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class DoctorDto {
    private String id;
    private String userId;
    private String fullName;
    private String email;
    private String specialization;
    private String licenseNumber;
    private String hospitalAffiliation;
    private List<String> assignedPatientIds = new ArrayList<>();
    private Instant createdAt;

    public DoctorDto() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getHospitalAffiliation() { return hospitalAffiliation; }
    public void setHospitalAffiliation(String hospitalAffiliation) { this.hospitalAffiliation = hospitalAffiliation; }

    public List<String> getAssignedPatientIds() { return assignedPatientIds; }
    public void setAssignedPatientIds(List<String> assignedPatientIds) { this.assignedPatientIds = assignedPatientIds; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
