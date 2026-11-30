package com.healthtwinai.controller;

import com.healthtwinai.dto.AlertDto;
import com.healthtwinai.dto.AlertReviewRequestDto;
import com.healthtwinai.entity.Alert;
import com.healthtwinai.entity.Doctor;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.entity.Role;
import com.healthtwinai.exception.ResourceNotFoundException;
import com.healthtwinai.exception.UnauthorizedAccessException;
import com.healthtwinai.repository.AlertRepository;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.security.UserPrincipal;
import com.healthtwinai.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/alerts")
@Tag(name = "Health Alerts", description = "Threshold-based clinical alert notifications and doctor reviews")
public class AlertController {

    private final AlertRepository alertRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;

    public AlertController(AlertRepository alertRepository,
                           PatientRepository patientRepository,
                           DoctorRepository doctorRepository,
                           DoctorService doctorService) {
        this.alertRepository = alertRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get health alerts for the currently logged-in patient")
    public ResponseEntity<List<AlertDto>> getMyAlerts(@AuthenticationPrincipal UserPrincipal principal) {
        Patient patient = patientRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));

        List<Alert> alerts = alertRepository.findByPatientIdOrderByCreatedAtDesc(patient.getId());
        return ResponseEntity.ok(alerts.stream().map(doctorService::toAlertDto).collect(Collectors.toList()));
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get health alerts for a specific patient (authorized doctor or admin)")
    public ResponseEntity<List<AlertDto>> getAlertsForPatient(@PathVariable String patientId,
                                                              @AuthenticationPrincipal UserPrincipal principal) {
        verifyAccess(principal, patientId);
        List<Alert> alerts = alertRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
        return ResponseEntity.ok(alerts.stream().map(doctorService::toAlertDto).collect(Collectors.toList()));
    }

    @PatchMapping("/{alertId}/review")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @Operation(summary = "Doctor reviews and adds clinical remarks to a patient alert")
    public ResponseEntity<AlertDto> reviewAlert(@PathVariable String alertId,
                                                @Valid @RequestBody AlertReviewRequestDto reviewDto,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        String reviewerId = principal.getId();
        if (principal.getRole() == Role.ROLE_DOCTOR) {
            Doctor doc = doctorRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            reviewerId = doc.getId();
        }

        AlertDto result = doctorService.reviewAlert(alertId, reviewerId, principal.getRole(), reviewDto);
        return ResponseEntity.ok(result);
    }

    private void verifyAccess(UserPrincipal principal, String patientId) {
        if (principal.getRole() == Role.ROLE_ADMIN) {
            if (!patientRepository.existsById(patientId)) {
                throw new ResourceNotFoundException("Patient not found: " + patientId);
            }
            return;
        }

        if (principal.getRole() == Role.ROLE_PATIENT) {
            Patient p = patientRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            if (!p.getId().equals(patientId)) {
                throw new UnauthorizedAccessException("Patients can only view their own alerts");
            }
        } else if (principal.getRole() == Role.ROLE_DOCTOR) {
            var doc = doctorRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            doctorService.verifyDoctorPatientAccess(doc.getId(), patientId);
        }
        else {
            throw new UnauthorizedAccessException("Role is not authorized to access alerts");
        }
    }
}
