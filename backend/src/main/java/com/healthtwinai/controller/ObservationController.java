package com.healthtwinai.controller;

import com.healthtwinai.dto.ObservationRequestDto;
import com.healthtwinai.dto.ObservationResponseDto;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.entity.Role;
import com.healthtwinai.exception.BadRequestException;
import com.healthtwinai.exception.ResourceNotFoundException;
import com.healthtwinai.exception.UnauthorizedAccessException;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.security.UserPrincipal;
import com.healthtwinai.service.DoctorService;
import com.healthtwinai.service.ObservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/observations")
@Tag(name = "Health Observations", description = "Vitals observation entry, history, and physiological tracking")
public class ObservationController {

    private final ObservationService observationService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;

    public ObservationController(ObservationService observationService,
                                 PatientRepository patientRepository,
                                 DoctorRepository doctorRepository,
                                 DoctorService doctorService) {
        this.observationService = observationService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
    }

    @PostMapping
    @Operation(summary = "Submit a new timestamped health observation (vitals, glucose, symptoms)")
    public ResponseEntity<ObservationResponseDto> addObservation(@AuthenticationPrincipal UserPrincipal principal,
                                                                 @Valid @RequestBody ObservationRequestDto dto) {
        String targetPatientId = dto.getPatientId();

        if (principal.getRole() == Role.ROLE_PATIENT) {
            Patient patient = patientRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            targetPatientId = patient.getId();
        } else if (principal.getRole() == Role.ROLE_DOCTOR) {
            if (targetPatientId == null) {
                throw new BadRequestException("patientId must be specified by doctor");
            }
            var doc = doctorRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            doctorService.verifyDoctorPatientAccess(doc.getId(), targetPatientId);
        } else if (principal.getRole() == Role.ROLE_ADMIN) {
            if (targetPatientId == null) {
                throw new BadRequestException("patientId must be specified by administrator");
            }
            if (!patientRepository.existsById(targetPatientId)) {
                throw new ResourceNotFoundException("Patient not found: " + targetPatientId);
            }
        } else {
            throw new UnauthorizedAccessException("Role is not authorized to submit observations");
        }

        ObservationResponseDto response = observationService.createObservation(targetPatientId, dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get historical observations for currently logged-in patient")
    public ResponseEntity<List<ObservationResponseDto>> getMyObservations(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "false") boolean ascending) {
        Patient patient = patientRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));

        return ResponseEntity.ok(observationService.getObservations(patient.getId(), ascending));
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get observations for a specific patient (authorized access only)")
    public ResponseEntity<List<ObservationResponseDto>> getObservationsForPatient(
            @PathVariable String patientId,
            @RequestParam(defaultValue = "false") boolean ascending,
            @AuthenticationPrincipal UserPrincipal principal) {
        verifyAccess(principal, patientId);
        return ResponseEntity.ok(observationService.getObservations(patientId, ascending));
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
                throw new UnauthorizedAccessException("Patients can only view their own observations");
            }
        } else if (principal.getRole() == Role.ROLE_DOCTOR) {
            var doc = doctorRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            doctorService.verifyDoctorPatientAccess(doc.getId(), patientId);
        }
        else {
            throw new UnauthorizedAccessException("Role is not authorized to access observations");
        }
    }
}
