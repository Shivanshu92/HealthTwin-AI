package com.healthtwinai.controller;

import com.healthtwinai.dto.DiabetesPredictionRequestDto;
import com.healthtwinai.dto.HeartPredictionRequestDto;
import com.healthtwinai.dto.PredictionResponseDto;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.entity.Role;
import com.healthtwinai.exception.BadRequestException;
import com.healthtwinai.exception.ResourceNotFoundException;
import com.healthtwinai.exception.UnauthorizedAccessException;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.security.UserPrincipal;
import com.healthtwinai.service.DoctorService;
import com.healthtwinai.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/predictions")
@Tag(name = "Disease Predictions", description = "Explainable machine learning risk predictions for Diabetes and Heart Disease")
public class PredictionController {

    private final PredictionService predictionService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;

    public PredictionController(PredictionService predictionService,
                                PatientRepository patientRepository,
                                DoctorRepository doctorRepository,
                                DoctorService doctorService) {
        this.predictionService = predictionService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
    }

    @GetMapping("/model-info")
    @Operation(summary = "Retrieve ML model metadata, datasets, and evaluation benchmarks")
    public ResponseEntity<Map<String, Object>> getModelInfo() {
        return ResponseEntity.ok(predictionService.getModelInfo());
    }

    @PostMapping("/diabetes")
    @Operation(summary = "Execute explainable Diabetes risk estimation via trained ML model")
    public ResponseEntity<PredictionResponseDto> predictDiabetes(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody DiabetesPredictionRequestDto request) {
        String targetPatientId = resolveTargetPatientId(principal, request.getPatientId());
        PredictionResponseDto response = predictionService.predictDiabetes(targetPatientId, request);
        return ResponseEntity.ok()
                .header("X-Clinical-Disclaimer", "Educational Decision-Support Prototype Only")
                .body(response);
    }

    @PostMapping("/heart-disease")
    @Operation(summary = "Execute explainable Heart Disease risk estimation via trained ML model")
    public ResponseEntity<PredictionResponseDto> predictHeartDisease(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody HeartPredictionRequestDto request) {
        String targetPatientId = resolveTargetPatientId(principal, request.getPatientId());
        PredictionResponseDto response = predictionService.predictHeartDisease(targetPatientId, request);
        return ResponseEntity.ok()
                .header("X-Clinical-Disclaimer", "Educational Decision-Support Prototype Only")
                .body(response);
    }

    @GetMapping({"/me", "/history"})
    @Operation(summary = "Get disease-risk prediction history for current patient or authorized target patient")
    public ResponseEntity<List<PredictionResponseDto>> getMyPredictionHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String patientId) {
        if (patientId != null && !patientId.isBlank()) {
            verifyAccess(principal, patientId);
            return ResponseEntity.ok(predictionService.getHistory(patientId));
        }
        if (principal.getRole() != Role.ROLE_PATIENT) {
            throw new BadRequestException("patientId is required for this role");
        }
        Patient patient = patientRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
        return ResponseEntity.ok(predictionService.getHistory(patient.getId()));
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get disease-risk prediction history for a specific patient (authorized access only)")
    public ResponseEntity<List<PredictionResponseDto>> getPredictionHistoryForPatient(
            @PathVariable String patientId,
            @AuthenticationPrincipal UserPrincipal principal) {
        verifyAccess(principal, patientId);
        return ResponseEntity.ok(predictionService.getHistory(patientId));
    }

    private String resolveTargetPatientId(UserPrincipal principal, String requestedPatientId) {
        if (principal.getRole() == Role.ROLE_PATIENT) {
            Patient patient = patientRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            return patient.getId();
        } else if (principal.getRole() == Role.ROLE_DOCTOR) {
            if (requestedPatientId == null) {
                throw new BadRequestException("Doctor must provide target patientId");
            }
            var doc = doctorRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            doctorService.verifyDoctorPatientAccess(doc.getId(), requestedPatientId);
            return requestedPatientId;
        } else if (principal.getRole() == Role.ROLE_ADMIN) {
            if (requestedPatientId == null) {
                throw new BadRequestException("Administrator must provide target patientId");
            }
            if (!patientRepository.existsById(requestedPatientId)) {
                throw new ResourceNotFoundException("Patient not found: " + requestedPatientId);
            }
            return requestedPatientId;
        }
        throw new UnauthorizedAccessException("Role is not authorized to request predictions");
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
                throw new UnauthorizedAccessException("Patients can only view their own prediction history");
            }
        } else if (principal.getRole() == Role.ROLE_DOCTOR) {
            var doc = doctorRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            doctorService.verifyDoctorPatientAccess(doc.getId(), patientId);
        }
        else {
            throw new UnauthorizedAccessException("Role is not authorized to access predictions");
        }
    }
}
