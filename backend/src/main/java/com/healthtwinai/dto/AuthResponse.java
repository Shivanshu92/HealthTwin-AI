package com.healthtwinai.dto;

import com.healthtwinai.entity.Role;

public class AuthResponse {

    private String token;
    private String tokenType = "Bearer";
    private String userId;
    private String email;
    private String fullName;
    private Role role;
    private String patientId;
    private String doctorId;
    private String message;

    public AuthResponse() {}

    public AuthResponse(String token, String userId, String email, String fullName, Role role, String patientId, String doctorId) {
        this.token = token;
        this.tokenType = "Bearer";
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.message = "Authentication successful";
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
