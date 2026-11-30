package com.healthtwinai.service;

import com.healthtwinai.dto.AlertDto;
import com.healthtwinai.dto.AlertReviewRequestDto;
import com.healthtwinai.dto.DoctorDto;
import com.healthtwinai.dto.PatientDto;
import com.healthtwinai.entity.Alert;
import com.healthtwinai.entity.Doctor;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.entity.Role;
import com.healthtwinai.exception.ResourceNotFoundException;
import com.healthtwinai.exception.UnauthorizedAccessException;
import com.healthtwinai.repository.AlertRepository;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AlertRepository alertRepository;
    private final AuditService auditService;

    public DoctorService(DoctorRepository doctorRepository,
                         PatientRepository patientRepository,
                         AlertRepository alertRepository,
                         AuditService auditService) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.alertRepository = alertRepository;
        this.auditService = auditService;
    }

    public DoctorDto getDoctorProfile(String userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for user: " + userId));
        return toDoctorDto(doctor);
    }

    public List<PatientDto> getAuthorizedPatients(String doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));

        List<Patient> patients;
        if (doctor.getAssignedPatientIds() != null && !doctor.getAssignedPatientIds().isEmpty()) {
            patients = patientRepository.findAllById(doctor.getAssignedPatientIds());
        } else {
            // Also check reciprocal mapping
            patients = patientRepository.findByAssignedDoctorIdsContaining(doctorId);
        }

        return patients.stream().map(this::toPatientDto).collect(Collectors.toList());
    }

    public void verifyDoctorPatientAccess(String doctorId, String patientId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));
        if (patientId == null || patientId.isBlank()) {
            throw new UnauthorizedAccessException("A patientId is required");
        }

        boolean assigned = (doctor.getAssignedPatientIds() != null && doctor.getAssignedPatientIds().contains(patientId));
        if (!assigned) {
            Patient p = patientRepository.findById(patientId)
                    .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientId));
            if (p.getAssignedDoctorIds() != null && p.getAssignedDoctorIds().contains(doctorId)) {
                assigned = true;
            }
        }

        if (!assigned) {
            throw new UnauthorizedAccessException("Doctor is not authorized to access patient records for patient: " + patientId);
        }
    }

    public void assignPatient(String doctorId, String patientId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientId));

        if (doctor.getAssignedPatientIds() == null) {
            doctor.setAssignedPatientIds(new java.util.ArrayList<>());
        }
        if (patient.getAssignedDoctorIds() == null) {
            patient.setAssignedDoctorIds(new java.util.ArrayList<>());
        }
        if (!doctor.getAssignedPatientIds().contains(patientId)) {
            doctor.getAssignedPatientIds().add(patientId);
            doctorRepository.save(doctor);
        }
        if (!patient.getAssignedDoctorIds().contains(doctorId)) {
            patient.getAssignedDoctorIds().add(doctorId);
            patientRepository.save(patient);
        }

        auditService.log(doctor.getUserId(), doctor.getEmail(), "ROLE_DOCTOR", "ASSIGN_PATIENT", "Patient", patientId, "Assigned patient to doctor", null);
    }

    public AlertDto reviewAlert(String alertId, String reviewerId, Role reviewerRole, AlertReviewRequestDto request) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));

        if (reviewerRole == Role.ROLE_DOCTOR) {
            verifyDoctorPatientAccess(reviewerId, alert.getPatientId());
        } else if (reviewerRole != Role.ROLE_ADMIN) {
            throw new UnauthorizedAccessException("Only doctors and administrators can review alerts");
        }

        alert.setStatus(request.getStatus());
        alert.setReviewedByDoctorId(reviewerRole == Role.ROLE_ADMIN ? "ADMIN_" + reviewerId : reviewerId);
        alert.setDoctorNotes(request.getDoctorNotes());
        alert.setReviewedAt(Instant.now());

        Alert saved = alertRepository.save(alert);
        auditService.log(reviewerId, null, reviewerRole.name(), "ALERT_REVIEWED", "Alert", alertId, "Alert status updated to " + request.getStatus(), null);

        return toAlertDto(saved);
    }

    public DoctorDto toDoctorDto(Doctor d) {
        DoctorDto dto = new DoctorDto();
        dto.setId(d.getId());
        dto.setUserId(d.getUserId());
        dto.setFullName(d.getFullName());
        dto.setEmail(d.getEmail());
        dto.setSpecialization(d.getSpecialization());
        dto.setLicenseNumber(d.getLicenseNumber());
        dto.setHospitalAffiliation(d.getHospitalAffiliation());
        dto.setAssignedPatientIds(d.getAssignedPatientIds());
        dto.setCreatedAt(d.getCreatedAt());
        return dto;
    }

    public PatientDto toPatientDto(Patient p) {
        PatientDto dto = new PatientDto();
        dto.setId(p.getId());
        dto.setUserId(p.getUserId());
        dto.setFullName(p.getFullName());
        dto.setEmail(p.getEmail());
        dto.setDateOfBirth(p.getDateOfBirth());
        dto.setAge(p.getAge());
        dto.setGender(p.getGender());
        dto.setBloodGroup(p.getBloodGroup());
        dto.setPhoneNumber(p.getPhoneNumber());
        dto.setEmergencyContact(p.getEmergencyContact());
        dto.setMedicalHistory(p.getMedicalHistory());
        dto.setAllergies(p.getAllergies());
        dto.setAssignedDoctorIds(p.getAssignedDoctorIds());
        dto.setCreatedAt(p.getCreatedAt());
        return dto;
    }

    public AlertDto toAlertDto(Alert a) {
        AlertDto dto = new AlertDto();
        dto.setId(a.getId());
        dto.setPatientId(a.getPatientId());
        dto.setObservationId(a.getObservationId());
        dto.setSeverity(a.getSeverity());
        dto.setCategory(a.getCategory());
        dto.setParameterName(a.getParameterName());
        dto.setObservedValue(a.getObservedValue());
        dto.setThresholdRule(a.getThresholdRule());
        dto.setMessage(a.getMessage());
        dto.setStatus(a.getStatus());
        dto.setReviewedByDoctorId(a.getReviewedByDoctorId());
        dto.setDoctorNotes(a.getDoctorNotes());
        dto.setReviewedAt(a.getReviewedAt());
        dto.setCreatedAt(a.getCreatedAt());
        return dto;
    }
}
